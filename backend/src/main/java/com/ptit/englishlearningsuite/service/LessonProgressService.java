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

        // Tìm bài học
        Lesson lesson = lessonRepository.findById(progressDto.getLessonId())
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        LessonProgress progress = lessonProgressRepository.findByAccountAndLesson(account, lesson)
                .orElse(new LessonProgress());

        progress.setAccount(account);
        progress.setLesson(lesson);
        
        // Calculate score based on actual data: 50% vocabulary + 50% speaking score
        int calculatedScore = calculateLessonScore(account, lesson, progress);
        progress.setScore(calculatedScore);
        
        progress.setCompleted(progressDto.isCompleted());
        // Ensure timeSpentSeconds is at least 1 if provided, to avoid 0 values
        Integer timeSpent = progressDto.getTimeSpentSeconds();
        if (timeSpent != null && timeSpent > 0) {
            progress.setTimeSpentSeconds(timeSpent);
        } else if (timeSpent != null && timeSpent == 0 && progressDto.isCompleted()) {
            // If completed but timeSpent is 0, set to 1 to ensure it's counted
            progress.setTimeSpentSeconds(1);
        } else {
            progress.setTimeSpentSeconds(timeSpent);
        }
        progress.setCompletedAt(progressDto.getCompletedAt() != null ? progressDto.getCompletedAt() : LocalDateTime.now());

        LessonProgress savedProgress = lessonProgressRepository.save(progress);
        
        // =================================================================
        // CẬP NHẬT ELO VÀ PROFICIENCY KHI HOÀN THÀNH BÀI HỌC
        // =================================================================
        if (progressDto.isCompleted()) {
            // Tính totalQuestions và correctAnswers từ lesson và calculated score
            int totalQuestions = calculateTotalQuestions(lesson);
            int correctAnswers = calculateCorrectAnswers(lesson, calculatedScore);
            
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
    
    /**
     * Tính điểm bài học dựa trên dữ liệu thực tế:
     * - 50% từ vựng (tỷ lệ từ đã nhớ)
     * - 50% speaking score (điểm luyện nói roleplay)
     * Method này có thể được gọi từ bên ngoài để tính lại điểm
     */
    public int calculateLessonScore(Account account, Lesson lesson, LessonProgress progress) {
        // 1. Tính điểm từ vựng (50%)
        long totalVocabularies = lesson.getVocabularies() != null ? lesson.getVocabularies().size() : 0;
        long rememberedVocabularies = totalVocabularies > 0 
            ? vocabularyProgressRepository.countRememberedVocabulariesByAccountAndLesson(account, lesson.getId())
            : 0;
        
        int vocabularyScore = 0;
        if (totalVocabularies > 0) {
            // Tỷ lệ từ đã nhớ (0-100)
            double vocabularyPercent = (rememberedVocabularies / (double) totalVocabularies) * 100.0;
            vocabularyScore = (int) Math.round(vocabularyPercent);
        } else {
            // Nếu không có từ vựng, cho điểm tối đa cho phần vocabulary
            vocabularyScore = 100;
        }
        
        // 2. Lấy speaking score (50%)
        Integer speakingScore = progress.getSpeakingScore();
        if (speakingScore == null) {
            speakingScore = 0;
        }
        
        // 3. Kiểm tra xem bài học có conversation không
        boolean hasConversations = lesson.getConversations() != null && !lesson.getConversations().isEmpty();
        
        // 4. Tính điểm tổng:
        // - Nếu có cả vocabulary và conversation: 50% vocabulary + 50% speaking
        // - Nếu chỉ có vocabulary: 100% vocabulary
        // - Nếu chỉ có conversation: 100% speaking (nếu có điểm)
        double finalScore;
        if (totalVocabularies > 0 && hasConversations) {
            // Có cả hai: 50% vocabulary + 50% speaking
            finalScore = (vocabularyScore * 0.5) + (speakingScore * 0.5);
        } else if (totalVocabularies > 0) {
            // Chỉ có vocabulary: 100% vocabulary
            finalScore = vocabularyScore;
        } else if (hasConversations) {
            // Chỉ có conversation: 100% speaking (hoặc 0 nếu chưa có điểm)
            finalScore = speakingScore;
        } else {
            // Không có cả hai: điểm mặc định 0
            finalScore = 0;
        }
        
        return (int) Math.round(finalScore);
    }
}