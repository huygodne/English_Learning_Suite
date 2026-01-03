package com.ptit.englishlearningsuite.service;

import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.Lesson;
import com.ptit.englishlearningsuite.entity.LessonProgress;
import com.ptit.englishlearningsuite.repository.LessonRepository;
import com.ptit.englishlearningsuite.repository.LessonProgressRepository;
import com.ptit.englishlearningsuite.util.HybridMathUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class LessonCalibrationTask {
    
    private static final Logger log = LoggerFactory.getLogger(LessonCalibrationTask.class);
    
    @Autowired
    private LessonRepository lessonRepository;
    
    @Autowired
    private LessonProgressRepository lessonProgressRepository;
    
    @Value("${lesson.calibration.enabled:true}")
    private boolean calibrationEnabled;
    
    @Value("${lesson.calibration.min-attempts:10}")
    private int minAttemptsForCalibration;
    
    @Value("${lesson.calibration.deviation-threshold:0.2}")
    private double deviationThreshold;
    
    @Value("${lesson.calibration.step:50}")
    private int calibrationStep;
    
    @Scheduled(cron = "0 0 2 * * SUN")
    @Transactional
    public void calibrateLessons() {
        if (!calibrationEnabled) {
            log.info("Lesson calibration is disabled");
            return;
        }
        
        log.info("Starting lesson calibration task");
        
        List<Lesson> lessonsToCalibrate = lessonRepository.findAll().stream()
                .filter(lesson -> lesson.getTotalAttempts() != null && 
                                 lesson.getTotalAttempts() >= minAttemptsForCalibration)
                .collect(Collectors.toList());
        
        log.info("Found {} lessons to calibrate", lessonsToCalibrate.size());
        
        int calibratedCount = 0;
        int errorCount = 0;
        
        for (Lesson lesson : lessonsToCalibrate) {
            try {
                if (calibrateLesson(lesson)) {
                    calibratedCount++;
                }
            } catch (Exception e) {
                errorCount++;
                log.error("Error calibrating lesson {}: {}", lesson.getId(), e.getMessage(), e);
            }
        }
        
        log.info("Calibration completed: {} lessons calibrated, {} errors", 
                 calibratedCount, errorCount);
    }
    
    private boolean calibrateLesson(Lesson lesson) {
        if (lesson.getTotalAttempts() == null || lesson.getTotalAttempts() < minAttemptsForCalibration) {
            return false;
        }
        
        List<LessonProgress> progresses = lessonProgressRepository.findAll().stream()
                .filter(progress -> progress.getLesson() != null && 
                                 progress.getLesson().getId().equals(lesson.getId()))
                .collect(Collectors.toList());
        
        if (progresses.isEmpty()) {
            return false;
        }
        
        double totalExpectedScore = 0.0;
        int validUsers = 0;
        
        for (LessonProgress progress : progresses) {
            Account account = progress.getAccount();
            if (account.getEloRating() != null) {
                double expectedScore = HybridMathUtils.calculateExpectedScore(
                    account.getEloRating(),
                    lesson.getDifficultyRating() != null ? lesson.getDifficultyRating() : 1500
                );
                totalExpectedScore += expectedScore;
                validUsers++;
            }
        }
        
        if (validUsers == 0) {
            return false;
        }
        
        double expectedPassRate = totalExpectedScore / validUsers;
        
        // Tính Actual Pass Rate
        long totalQuestions = lesson.getTotalAttempts() * calculateAverageQuestionsPerLesson(lesson);
        if (totalQuestions == 0) {
            return false;
        }
        
        double actualPassRate = (double) lesson.getTotalCorrectAnswers() / totalQuestions;
        
        double deviation = actualPassRate - expectedPassRate;
        
        log.debug("Lesson {}: Expected={:.2f}, Actual={:.2f}, Deviation={:.2f}", 
                 lesson.getId(), expectedPassRate, actualPassRate, deviation);
        
        if (Math.abs(deviation) > deviationThreshold) {
            int currentDifficulty = lesson.getDifficultyRating() != null 
                    ? lesson.getDifficultyRating() 
                    : 1500;
            
            int newDifficulty;
            if (deviation > 0) {
                newDifficulty = currentDifficulty - calibrationStep;
                log.info("Lesson {}: Decreasing difficulty from {} to {} (deviation: {:.2f})", 
                        lesson.getId(), currentDifficulty, newDifficulty, deviation);
            } else {
                newDifficulty = currentDifficulty + calibrationStep;
                log.info("Lesson {}: Increasing difficulty from {} to {} (deviation: {:.2f})", 
                        lesson.getId(), currentDifficulty, newDifficulty, deviation);
            }
            
            newDifficulty = Math.max(1000, Math.min(2500, newDifficulty));
            lesson.setDifficultyRating(newDifficulty);
            lessonRepository.save(lesson);
            
            return true;
        }
        
        return false;
    }
    

    private int calculateAverageQuestionsPerLesson(Lesson lesson) {
        if (lesson.getPracticeQuestions() == null || lesson.getPracticeQuestions().isEmpty()) {
            return 1;
        }
        return lesson.getPracticeQuestions().size();
    }
    

    @Transactional
    public void calibrateLessonManually(Long lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found: " + lessonId));
        
        calibrateLesson(lesson);
    }
}

