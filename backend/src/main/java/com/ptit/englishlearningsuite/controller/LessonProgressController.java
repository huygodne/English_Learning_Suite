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

    @Autowired
    private LessonProgressRepository lessonProgressRepository;
    @Autowired
    private AccountService accountService;
    @Autowired
    private LessonRepository lessonRepository;

    @PostMapping("/complete")
    public ResponseEntity<?> completeLesson(@RequestBody LessonProgressDTO progressDto) {
        try {
            lessonProgressService.completeLesson(progressDto);
            return ResponseEntity.ok().body("Tiến trình bài học đã được lưu thành công.\n");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi khi lưu tiến trình bài học: " + e.getMessage());
        }
    }

    @PostMapping("/speaking")
    public ResponseEntity<?> saveSpeakingScore(@RequestBody SpeakingScoreDTO request) {
        try {
            Account currentAccount = accountService.getCurrentAccount();
            Lesson lesson = lessonRepository.findById(request.getLessonId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài học với ID: " + request.getLessonId()));

            Optional<LessonProgress> existingProgress = lessonProgressRepository.findByAccountAndLesson(currentAccount, lesson);

            LessonProgress progress;

            if (existingProgress.isPresent()) {
                progress = existingProgress.get();

                Integer oldScore = progress.getSpeakingScore() == null ? 0 : progress.getSpeakingScore();
                if (request.getScore() > oldScore) {
                    progress.setSpeakingScore(request.getScore());
                }
            } else {
                progress = new LessonProgress();
                progress.setAccount(currentAccount);
                progress.setLesson(lesson);
                progress.setScore(0); // Điểm vocab mặc định
                progress.setSpeakingScore(request.getScore());
                progress.setCompleted(false);
            }

            progress.setCompletedAt(LocalDateTime.now());
            
            int calculatedScore = lessonProgressService.calculateLessonScore(currentAccount, lesson, progress);
            progress.setScore(calculatedScore);

            lessonProgressRepository.save(progress);

            return ResponseEntity.ok("Điểm nói đã được cập nhật thành công.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi khi lưu điểm nói: " + e.getMessage());
        }
    }

}