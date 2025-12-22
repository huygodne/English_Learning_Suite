package com.ptit.englishlearningsuite.controller;

import com.ptit.englishlearningsuite.dto.LessonAnalysisResult;
import com.ptit.englishlearningsuite.entity.Lesson;
import com.ptit.englishlearningsuite.repository.LessonRepository;
import com.ptit.englishlearningsuite.service.LessonAIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Admin endpoints to trigger AI analysis for lessons.
 * - analyze: trả về gợi ý (không ghi DB)
 * - apply: chạy analyze và ghi kết quả vào Lesson
 */
@RestController
@RequestMapping("/api/admin/lessons/ai")
public class LessonAIController {

    @Autowired
    private LessonAIService lessonAIService;

    @Autowired
    private LessonRepository lessonRepository;

    /**
     * Chạy AI phân tích và trả về JSON gợi ý (không ghi DB).
     */
    @PostMapping("/analyze/{lessonId}")
    public ResponseEntity<?> analyzeLesson(@PathVariable Long lessonId) {
        try {
            Lesson lesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + lessonId));

            LessonAnalysisResult result = lessonAIService.analyzeLesson(lesson);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error: " + e.getMessage());
        }
    }

    /**
     * Chạy AI phân tích, sau đó ghi kết quả vào Lesson (difficulty + weights).
     */
    @PostMapping("/apply/{lessonId}")
    public ResponseEntity<?> analyzeAndApply(@PathVariable Long lessonId) {
        try {
            Lesson lesson = lessonRepository.findById(lessonId)
                    .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + lessonId));

            LessonAnalysisResult result = lessonAIService.analyzeLesson(lesson);
            lessonAIService.applyAnalysisResult(lesson, result);

            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal server error: " + e.getMessage());
        }
    }
}

