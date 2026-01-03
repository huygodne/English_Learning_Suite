package com.ptit.englishlearningsuite.service;

import com.ptit.englishlearningsuite.dto.LessonProgressDTO;
import com.ptit.englishlearningsuite.dto.LessonSessionResult;
import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.Lesson;
import com.ptit.englishlearningsuite.entity.LessonProgress;
import com.ptit.englishlearningsuite.repository.AccountRepository;
import com.ptit.englishlearningsuite.repository.LessonRepository;
import com.ptit.englishlearningsuite.repository.LessonProgressRepository;
import com.ptit.englishlearningsuite.repository.VocabularyProgressRepository;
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
    
    @Autowired
    private VocabularyProgressRepository vocabularyProgressRepository;

    @Transactional
    public LessonProgress completeLesson(LessonProgressDTO progressDto) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        Account account = accountRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + currentUsername));

        Lesson lesson = lessonRepository.findById(progressDto.getLessonId())
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        LessonProgress progress = lessonProgressRepository.findByAccountAndLesson(account, lesson)
                .orElse(new LessonProgress());

        progress.setAccount(account);
        progress.setLesson(lesson);
        
        int calculatedScore = calculateLessonScore(account, lesson, progress);
        progress.setScore(calculatedScore);
        
        progress.setCompleted(progressDto.isCompleted());
        Integer timeSpent = progressDto.getTimeSpentSeconds();
        if (timeSpent != null && timeSpent > 0) {
            progress.setTimeSpentSeconds(timeSpent);
        } else if (timeSpent != null && timeSpent == 0 && progressDto.isCompleted()) {
            progress.setTimeSpentSeconds(1);
        } else {
            progress.setTimeSpentSeconds(timeSpent);
        }
        progress.setCompletedAt(progressDto.getCompletedAt() != null ? progressDto.getCompletedAt() : LocalDateTime.now());

        LessonProgress savedProgress = lessonProgressRepository.save(progress);
        
        if (progressDto.isCompleted()) {
            int totalQuestions = calculateTotalQuestions(lesson);
            int correctAnswers = calculateCorrectAnswers(lesson, calculatedScore);
            
            LessonSessionResult sessionResult = new LessonSessionResult();
            sessionResult.setUserId(account.getId());
            sessionResult.setLessonId(lesson.getId());
            sessionResult.setTotalQuestions(totalQuestions);
            sessionResult.setCorrectAnswers(correctAnswers);
            
            recommendationService.processSessionResult(sessionResult);
        }
        
        return savedProgress;
    }
    
    private int calculateTotalQuestions(Lesson lesson) {
        if (lesson.getPracticeQuestions() == null || lesson.getPracticeQuestions().isEmpty()) {
            // Nếu không có câu hỏi, trả về 1 để tránh chia cho 0
            return 1;
        }
        return lesson.getPracticeQuestions().size();
    }
    
    private int calculateCorrectAnswers(Lesson lesson, int score) {
        int totalQuestions = calculateTotalQuestions(lesson);
        double correctAnswersDouble = (score / 100.0) * totalQuestions;
        return (int) Math.round(correctAnswersDouble);
    }
    
    public int calculateLessonScore(Account account, Lesson lesson, LessonProgress progress) {
        // 1. Tính điểm từ vựng (50%)
        long totalVocabularies = lesson.getVocabularies() != null ? lesson.getVocabularies().size() : 0;
        long rememberedVocabularies = totalVocabularies > 0 
            ? vocabularyProgressRepository.countRememberedVocabulariesByAccountAndLesson(account, lesson.getId())
            : 0;
        
        int vocabularyScore = 0;
        if (totalVocabularies > 0) {
            double vocabularyPercent = (rememberedVocabularies / (double) totalVocabularies) * 100.0;
            vocabularyScore = (int) Math.round(vocabularyPercent);
        } else {
            vocabularyScore = 100;
        }
        
        Integer speakingScore = progress.getSpeakingScore();
        if (speakingScore == null) {
            speakingScore = 0;
        }
        
        boolean hasConversations = lesson.getConversations() != null && !lesson.getConversations().isEmpty();
        
        double finalScore;
        if (totalVocabularies > 0 && hasConversations) {
            finalScore = (vocabularyScore * 0.5) + (speakingScore * 0.5);
        } else if (totalVocabularies > 0) {
            finalScore = vocabularyScore;
        } else if (hasConversations) {
            finalScore = speakingScore;
        } else {
            finalScore = 0;
        }
        
        return (int) Math.round(finalScore);
    }
}