package com.ptit.englishlearningsuite.service;

import com.ptit.englishlearningsuite.dto.LessonProgressDTO;
import com.ptit.englishlearningsuite.dto.LessonSessionResult;
import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.Lesson;
import com.ptit.englishlearningsuite.entity.LessonProgress;
import com.ptit.englishlearningsuite.repository.AccountRepository;
import com.ptit.englishlearningsuite.repository.LessonRepository;
import com.ptit.englishlearningsuite.repository.LessonProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LessonProgressService {

    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private LessonRepository lessonRepository;
    
    @Autowired
    private RecommendationService recommendationService;

    @Transactional
    public LessonProgress completeLesson(LessonProgressDTO progressDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        Account account = accountRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + currentUsername));

        // Tìm bài học
        Lesson lesson = lessonRepository.findById(progressDto.getLessonId())
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        LessonProgress progress = lessonProgressRepository.findByAccountAndLesson(account, lesson)
                .orElse(new LessonProgress());

        progress.setAccount(account);
        progress.setLesson(lesson);
        progress.setScore(progressDto.getScore());
        progress.setCompleted(progressDto.isCompleted());
        progress.setTimeSpentSeconds(progressDto.getTimeSpentSeconds());
        progress.setCompletedAt(progressDto.getCompletedAt() != null ? progressDto.getCompletedAt() : LocalDateTime.now());

        LessonProgress savedProgress = lessonProgressRepository.save(progress);
        
        // =================================================================
        // CẬP NHẬT ELO VÀ PROFICIENCY KHI HOÀN THÀNH BÀI HỌC
        // =================================================================
        if (progressDto.isCompleted()) {
            // Tính totalQuestions và correctAnswers từ lesson và score
            int totalQuestions = calculateTotalQuestions(lesson);
            int correctAnswers = calculateCorrectAnswers(lesson, progressDto.getScore());
            
            // Tạo LessonSessionResult và gọi processSessionResult
            LessonSessionResult sessionResult = new LessonSessionResult();
            sessionResult.setUserId(account.getId());
            sessionResult.setLessonId(lesson.getId());
            sessionResult.setTotalQuestions(totalQuestions);
            sessionResult.setCorrectAnswers(correctAnswers);
            
            recommendationService.processSessionResult(sessionResult);
        }
        
        return savedProgress;
    }
    
    /**
     * Tính tổng số câu hỏi trong bài học
     */
    private int calculateTotalQuestions(Lesson lesson) {
        if (lesson.getPracticeQuestions() == null || lesson.getPracticeQuestions().isEmpty()) {
            // Nếu không có câu hỏi, trả về 1 để tránh chia cho 0
            return 1;
        }
        return lesson.getPracticeQuestions().size();
    }
    
    /**
     * Tính số câu trả lời đúng dựa trên score (0-100)
     * correctAnswers = (score / 100) * totalQuestions
     */
    private int calculateCorrectAnswers(Lesson lesson, int score) {
        int totalQuestions = calculateTotalQuestions(lesson);
        // Score từ 0-100, chuyển thành số câu đúng
        double correctAnswersDouble = (score / 100.0) * totalQuestions;
        return (int) Math.round(correctAnswersDouble);
    }
}