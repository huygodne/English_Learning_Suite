package com.ptit.englishlearningsuite.controller;

import com.ptit.englishlearningsuite.dto.*;
import com.ptit.englishlearningsuite.dto.LessonAnalysisResult;
import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.Lesson;
import com.ptit.englishlearningsuite.repository.LessonRepository;
import com.ptit.englishlearningsuite.service.LessonAIService;
import com.ptit.englishlearningsuite.service.LessonService;
import com.ptit.englishlearningsuite.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@CrossOrigin(origins = "*")
public class LessonController {

    @Autowired
    private LessonService lessonService;

    @Autowired
    private LessonAIService lessonAIService;

    @Autowired
    private LessonRepository lessonRepository;

    @GetMapping
    public ResponseEntity<?> getAllLessons(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        List<LessonSummaryDTO> allLessons = lessonService.getAllLessons();
        
        // Nếu không có pagination params, trả về array như cũ (backward compatible)
        if (page == null && size == null) {
            return ResponseEntity.ok(allLessons);
        }
        
        // Có pagination params, trả về object với pagination info
        int pageNum = page != null ? page : 0;
        int sizeNum = size != null ? size : 10;
        int total = allLessons.size();
        int start = pageNum * sizeNum;
        int end = Math.min(start + sizeNum, total);
        List<LessonSummaryDTO> paginatedLessons = start < total 
                ? allLessons.subList(start, end)
                : new java.util.ArrayList<>();
        
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("lessons", paginatedLessons);
        response.put("total", total);
        response.put("page", pageNum);
        response.put("size", sizeNum);
        response.put("totalPages", (int) Math.ceil((double) total / sizeNum));
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LessonDetailDTO> getLessonDetails(@PathVariable Long id) {
        try {
            LessonDetailDTO lessonDto = lessonService.getLessonById(id);
            return ResponseEntity.ok(lessonDto);
        } catch (RuntimeException e) {
            System.err.println("Error fetching lesson details for ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            System.err.println("Unexpected error fetching lesson details for ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ResponseEntity<?> createLesson(@RequestBody LessonRequestDTO request) {
        var lesson = lessonService.createLesson(request);

        if (Boolean.TRUE.equals(request.getAnalyzeWithAI())) {
            try {
                LessonAnalysisResult analysis = lessonAIService.analyzeLesson(lesson);

                if (isDefaultAnalysis(analysis)) {
                    analysis = lessonAIService.analyzeWithRules(lesson);
                }

                lessonAIService.applyAnalysisResult(lesson, analysis);
            } catch (Exception e) {
                System.err.println("AI analysis failed for lesson " + lesson.getId() + ": " + e.getMessage());
            }
        }

        return ResponseEntity.ok(lessonService.getLessonById(lesson.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ResponseEntity<?> updateLesson(@PathVariable Long id, @RequestBody LessonRequestDTO request) {
        var lesson = lessonService.updateLesson(id, request);

        if (Boolean.TRUE.equals(request.getAnalyzeWithAI())) {
            try {
                LessonAnalysisResult analysis = lessonAIService.analyzeLesson(lesson);

                if (isDefaultAnalysis(analysis)) {
                    analysis = lessonAIService.analyzeWithRules(lesson);
                }

                lessonAIService.applyAnalysisResult(lesson, analysis);
            } catch (Exception e) {
                System.err.println("AI analysis failed for lesson " + lesson.getId() + ": " + e.getMessage());
            }
        }

        return ResponseEntity.ok(lessonService.getLessonById(lesson.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ResponseEntity<?> deleteLesson(@PathVariable Long id) {
        try {
            Account currentAccount = SecurityUtils.getAuthenticatedAccount();
            Lesson lesson = lessonRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Lesson not found"));
            
            if (!"ADMIN".equalsIgnoreCase(currentAccount.getRole())) {
                if (lesson.getTeacher() == null || !lesson.getTeacher().getId().equals(currentAccount.getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Bạn chỉ có thể xóa bài học của chính mình");
                }
            }
            
            lessonService.deleteLesson(id);
            return ResponseEntity.ok("Deleted Lesson ID: " + id);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/submit-practice")
    public ResponseEntity<?> submitPractice(
            @PathVariable Long id,
            @RequestBody PracticeSubmissionDTO submission) {
        try {
            // Validate input
            if (submission.getQuestionId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error: questionId is required");
            }
            if (submission.getSelectedOptionId() == null && 
                (submission.getTextAnswer() == null || submission.getTextAnswer().trim().isEmpty())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error: selectedOptionId or textAnswer is required");
            }

            PracticeSubmissionResponseDTO response = lessonService.submitPractice(id, submission);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal server error: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/submit-answer")
    public ResponseEntity<?> submitAnswer(
            @PathVariable Long id,
            @RequestBody AnswerSubmissionDTO submission) {
        try {
            if (submission.getQuestionId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error: questionId is required");
            }
            if (submission.getSelectedOptionId() == null && 
                (submission.getTextAnswer() == null || submission.getTextAnswer().trim().isEmpty())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error: selectedOptionId or textAnswer is required");
            }

            AnswerSubmissionResponseDTO response = lessonService.submitAnswer(id, submission);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal server error: " + e.getMessage());
        }
    }

    private boolean isDefaultAnalysis(LessonAnalysisResult r) {
        if (r == null) return true;
        boolean diffDefault = r.getDifficultyRating() == null || r.getDifficultyRating() == 1500;
        boolean gwDefault = r.getGrammarWeight() == null || Math.abs(r.getGrammarWeight() - 0.33) < 0.0001;
        boolean vwDefault = r.getVocabWeight() == null || Math.abs(r.getVocabWeight() - 0.33) < 0.0001;
        boolean lwDefault = r.getListeningWeight() == null || Math.abs(r.getListeningWeight() - 0.34) < 0.0001;
        return diffDefault && gwDefault && vwDefault && lwDefault;
    }
}