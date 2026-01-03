package com.ptit.englishlearningsuite.controller;

import com.ptit.englishlearningsuite.dto.LessonProgressDTO;
import com.ptit.englishlearningsuite.dto.SpeakingScoreDTO;
import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.Lesson;
import com.ptit.englishlearningsuite.entity.LessonProgress;
import com.ptit.englishlearningsuite.repository.LessonProgressRepository;
import com.ptit.englishlearningsuite.repository.LessonRepository;
import com.ptit.englishlearningsuite.service.AccountService;
import com.ptit.englishlearningsuite.service.LessonProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/progress/lessons")
public class LessonProgressController {

    @Autowired
    private LessonProgressService lessonProgressService;

    // --- CÁC DEPENDENCY CẦN THÊM CHO PHẦN SPEAKING ---
    @Autowired
    private LessonProgressRepository lessonProgressRepository;
    @Autowired
    private AccountService accountService;
    @Autowired
    private LessonRepository lessonRepository;

    // 1. API: Lưu tiến độ chung (Từ vựng, Hoàn thành bài...)
    @PostMapping("/complete")
    public ResponseEntity<?> completeLesson(@RequestBody LessonProgressDTO progressDto) {
        try {
            lessonProgressService.completeLesson(progressDto);
            return ResponseEntity.ok().body("Lesson progress saved successfully.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error saving lesson progress: " + e.getMessage());
        }
    }

    // 2. API: Lưu điểm Luyện nói (Gộp từ SpeakingProgressController sang)
    @PostMapping("/speaking")
    public ResponseEntity<?> saveSpeakingScore(@RequestBody SpeakingScoreDTO request) {
        try {
            // Lấy Account và Lesson
            Account currentAccount = accountService.getCurrentAccount();
            Lesson lesson = lessonRepository.findById(request.getLessonId())
                    .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + request.getLessonId()));

            // Tìm tiến độ cũ
            Optional<LessonProgress> existingProgress = lessonProgressRepository.findByAccountAndLesson(currentAccount, lesson);

            LessonProgress progress;

            if (existingProgress.isPresent()) {
                progress = existingProgress.get();

                // Logic: Chỉ cập nhật nếu điểm mới CAO HƠN điểm cũ
                Integer oldScore = progress.getSpeakingScore() == null ? 0 : progress.getSpeakingScore();
                if (request.getScore() > oldScore) {
                    progress.setSpeakingScore(request.getScore());
                }
            } else {
                // Chưa có tiến độ -> Tạo mới
                progress = new LessonProgress();
                progress.setAccount(currentAccount);
                progress.setLesson(lesson);
                progress.setScore(0); // Điểm vocab mặc định
                progress.setSpeakingScore(request.getScore());
                progress.setCompleted(false);
            }

            // Cập nhật thời gian
            progress.setCompletedAt(LocalDateTime.now());
            
            // Recalculate lesson score based on vocabulary and speaking score
            int calculatedScore = lessonProgressService.calculateLessonScore(currentAccount, lesson, progress);
            progress.setScore(calculatedScore);

            lessonProgressRepository.save(progress);

            return ResponseEntity.ok("Speaking score updated successfully.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error saving speaking score: " + e.getMessage());
        }
    }

    // DTO class dùng cho request speaking (Để gọn trong file này hoặc tách ra tùy bạn)

}