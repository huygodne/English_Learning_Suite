package com.ptit.englishlearningsuite.service;

import com.ptit.englishlearningsuite.dto.LessonSessionResult;
import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.Lesson;
import com.ptit.englishlearningsuite.entity.Test;
import com.ptit.englishlearningsuite.repository.AccountRepository;
import com.ptit.englishlearningsuite.repository.LessonRepository;
import com.ptit.englishlearningsuite.repository.TestRepository;
import com.ptit.englishlearningsuite.util.HybridMathUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private com.ptit.englishlearningsuite.repository.LessonProgressRepository lessonProgressRepository;
    
    @Autowired
    private TestRepository testRepository;

    @Transactional(readOnly = true)
    public List<Lesson> getRecommendedLessons(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));

        int userEloRating = account.getEloRating() != null ? account.getEloRating() : 1500;

        List<Lesson> allActiveLessons = lessonRepository.findAll().stream()
                .filter(lesson -> {
                    return lesson.getIsActive() != null && lesson.getIsActive();
                })
                .collect(Collectors.toList());

        Set<Long> learnedLessonIds = lessonProgressRepository.findAllByAccount(account).stream()
                .map(progress -> progress.getLesson().getId())
                .collect(Collectors.toSet());

        allActiveLessons = allActiveLessons.stream()
                .filter(lesson -> !learnedLessonIds.contains(lesson.getId()))
                .collect(Collectors.toList());
        List<Lesson> filteredLessons = allActiveLessons.stream()
                .filter(lesson -> {
                    int lessonDifficulty = lesson.getDifficultyRating() != null 
                            ? lesson.getDifficultyRating() 
                            : 1500; // Mặc định 1500 nếu null
                    
                    return lessonDifficulty >= (userEloRating - 150)
                        && lessonDifficulty <= (userEloRating + 150);
                })
                .collect(Collectors.toList());

        if (filteredLessons.isEmpty()) {
            filteredLessons = allActiveLessons.stream()
                    .filter(lesson -> {
                        int lessonDifficulty = lesson.getDifficultyRating() != null 
                                ? lesson.getDifficultyRating() 
                                : 1500;
                        return lessonDifficulty >= (userEloRating - 300)
                            && lessonDifficulty <= (userEloRating + 300);
                    })
                    .collect(Collectors.toList());
        }
        double[] userNeedsVector = createUserNeedsVector(account);

        List<LessonWithSimilarity> lessonsWithSimilarity = filteredLessons.stream()
                .map(lesson -> {
                    // Tạo Lesson Content Vector
                    double[] lessonVector = createLessonVector(lesson);
                    
                    // Tính Cosine Similarity
                    double similarity = HybridMathUtils.calculateCosineSimilarity(
                            userNeedsVector, 
                            lessonVector
                    );
                    
                    return new LessonWithSimilarity(lesson, similarity);
                })
                .sorted((a, b) -> Double.compare(b.similarity, a.similarity)) // Sắp xếp giảm dần
                .collect(Collectors.toList());

        // Trả về Top 5 bài học
        return lessonsWithSimilarity.stream()
                .limit(5)
                .map(lws -> lws.lesson)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public List<LessonWithSimilarity> getRecommendedLessonsWithSimilarity(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));

        int userEloRating = account.getEloRating() != null ? account.getEloRating() : 1500;

        List<Lesson> allActiveLessons = lessonRepository.findAll().stream()
                .filter(lesson -> {
                    // Chỉ lấy bài học đang active
                    return lesson.getIsActive() != null && lesson.getIsActive();
                })
                .collect(Collectors.toList());
        Set<Long> learnedLessonIds = lessonProgressRepository.findAllByAccount(account).stream()
                .map(progress -> progress.getLesson().getId())
                .collect(Collectors.toSet());

        // Loại bỏ các bài học đã có tiến độ (chỉ giữ lại bài học chưa học)
        allActiveLessons = allActiveLessons.stream()
                .filter(lesson -> !learnedLessonIds.contains(lesson.getId()))
                .collect(Collectors.toList());

        // GIAI ĐOẠN 1: ADAPTIVE FILTERING (Lọc theo độ khó)
        List<Lesson> filteredLessons = allActiveLessons.stream()
                .filter(lesson -> {
                    int lessonDifficulty = lesson.getDifficultyRating() != null 
                            ? lesson.getDifficultyRating() 
                            : 1500;
                    return lessonDifficulty >= (userEloRating - 150) 
                        && lessonDifficulty <= (userEloRating + 150);
                })
                .collect(Collectors.toList());

        // Nếu không có bài học nào phù hợp, mở rộng khoảng tìm kiếm
        if (filteredLessons.isEmpty()) {
            filteredLessons = allActiveLessons.stream()
                    .filter(lesson -> {
                        int lessonDifficulty = lesson.getDifficultyRating() != null 
                                ? lesson.getDifficultyRating() 
                                : 1500;
                        return lessonDifficulty >= (userEloRating - 300) 
                            && lessonDifficulty <= (userEloRating + 300);
                    })
                    .collect(Collectors.toList());
        }

        // GIAI ĐOẠN 2: CONTENT-BASED FILTERING
        double[] userNeedsVector = createUserNeedsVector(account);

        // Tính similarity cho từng lesson và sắp xếp
        List<LessonWithSimilarity> lessonsWithSimilarity = filteredLessons.stream()
                .map(lesson -> {
                    double[] lessonVector = createLessonVector(lesson);
                    double similarity = HybridMathUtils.calculateCosineSimilarity(
                            userNeedsVector, 
                            lessonVector
                    );
                    return new LessonWithSimilarity(lesson, similarity);
                })
                .sorted((a, b) -> Double.compare(b.similarity, a.similarity))
                .collect(Collectors.toList());

        // Trả về Top 5 bài học với similarity
        return lessonsWithSimilarity.stream()
                .limit(5)
                .collect(Collectors.toList());
    }

    private double[] createUserNeedsVector(Account account) {
        double grammarNeed = 1.0 - (account.getGrammarProficiency() != null 
                ? account.getGrammarProficiency() 
                : 0.0);
        double vocabNeed = 1.0 - (account.getVocabProficiency() != null 
                ? account.getVocabProficiency() 
                : 0.0);
        double listeningNeed = 1.0 - (account.getListeningProficiency() != null 
                ? account.getListeningProficiency() 
                : 0.0);

        // Đảm bảo giá trị nằm trong khoảng [0.0, 1.0]
        grammarNeed = Math.max(0.0, Math.min(1.0, grammarNeed));
        vocabNeed = Math.max(0.0, Math.min(1.0, vocabNeed));
        listeningNeed = Math.max(0.0, Math.min(1.0, listeningNeed));

        return new double[]{grammarNeed, vocabNeed, listeningNeed};
    }

    private double[] createLessonVector(Lesson lesson) {
        double grammarWeight = lesson.getGrammarWeight() != null 
                ? lesson.getGrammarWeight() 
                : 0.33;
        double vocabWeight = lesson.getVocabWeight() != null 
                ? lesson.getVocabWeight() 
                : 0.33;
        double listeningWeight = lesson.getListeningWeight() != null 
                ? lesson.getListeningWeight() 
                : 0.34;

        // Đảm bảo giá trị hợp lệ
        grammarWeight = Math.max(0.0, Math.min(1.0, grammarWeight));
        vocabWeight = Math.max(0.0, Math.min(1.0, vocabWeight));
        listeningWeight = Math.max(0.0, Math.min(1.0, listeningWeight));

        return new double[]{grammarWeight, vocabWeight, listeningWeight};
    }

    /**
     * Xử lý kết quả của một session làm bài học (sau khi hoàn thành toàn bộ bài học)
     * Cập nhật Elo Rating, Proficiency và tracking fields
     * 
     * @param sessionResult DTO chứa thông tin session (lessonId, userId, totalQuestions, correctAnswers)
     */
    @Transactional
    public void processSessionResult(LessonSessionResult sessionResult) {
        if (sessionResult == null) {
            throw new IllegalArgumentException("LessonSessionResult cannot be null");
        }
        
        Account account = accountRepository.findById(sessionResult.getUserId())
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + sessionResult.getUserId()));
        
        Lesson lesson = lessonRepository.findById(sessionResult.getLessonId())
                .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + sessionResult.getLessonId()));
        
        // Tính actualScore từ tỷ lệ đúng
        double actualScore = sessionResult.getActualScore();
        
        // Khởi tạo giá trị mặc định nếu null
        int userElo = account.getEloRating() != null ? account.getEloRating() : 1500;
        int lessonDifficulty = lesson.getDifficultyRating() != null 
                ? lesson.getDifficultyRating() 
                : 1500;
        
        // =================================================================
        // PHẦN 1: CẬP NHẬT ELO RATING (CHỈ CHO USER)
        // =================================================================
        // Không cập nhật Difficulty Rating của Lesson sau mỗi session
        // Lesson Difficulty sẽ được điều chỉnh bởi Calibration Task
        
        double expectedScore = HybridMathUtils.calculateExpectedScore(userElo, lessonDifficulty);
        int newUserElo = HybridMathUtils.calculateNewElo(userElo, lessonDifficulty, actualScore);
        account.setEloRating(newUserElo);
        
        // =================================================================
        // PHẦN 2: CẬP NHẬT PROFICIENCY
        // =================================================================
        updateProficiency(account, lesson, actualScore);
        
        // =================================================================
        // PHẦN 3: CẬP NHẬT TRACKING FIELDS
        // =================================================================
        lesson.setTotalAttempts(lesson.getTotalAttempts() + 1);
        lesson.setTotalCorrectAnswers(
            lesson.getTotalCorrectAnswers() + sessionResult.getCorrectAnswers()
        );
        
        // Lưu tất cả thay đổi xuống database
        accountRepository.save(account);
        lessonRepository.save(lesson);
    }
    
    /**
     * Cập nhật Proficiency dựa trên actualScore và weights của bài học
     */
    private void updateProficiency(Account account, Lesson lesson, double actualScore) {
        double grammarWeight = lesson.getGrammarWeight() != null 
                ? lesson.getGrammarWeight() 
                : 0.33;
        double vocabWeight = lesson.getVocabWeight() != null
                ? lesson.getVocabWeight() 
                : 0.33;
        double listeningWeight = lesson.getListeningWeight() != null 
                ? lesson.getListeningWeight() 
                : 0.34;
        
        // Hệ số thay đổi proficiency dựa trên actualScore
        // actualScore từ 0.0 đến 1.0 → improvementFactor từ -0.05 đến +0.05
        // Điểm càng cao thì cải thiện càng nhiều
        double improvementFactor = (actualScore - 0.5) * 0.1; // -0.05 đến +0.05
        
        // Cập nhật Grammar Proficiency
        double currentGrammar = account.getGrammarProficiency() != null 
                ? account.getGrammarProficiency() 
                : 0.0;
        double newGrammar = currentGrammar + (grammarWeight * improvementFactor);
        account.setGrammarProficiency(Math.max(0.0, Math.min(1.0, newGrammar)));
        
        // Cập nhật Vocab Proficiency
        double currentVocab = account.getVocabProficiency() != null 
                ? account.getVocabProficiency() 
                : 0.0;
        double newVocab = currentVocab + (vocabWeight * improvementFactor);
        account.setVocabProficiency(Math.max(0.0, Math.min(1.0, newVocab)));
        
        // Cập nhật Listening Proficiency
        double currentListening = account.getListeningProficiency() != null 
                ? account.getListeningProficiency() 
                : 0.0;
        double newListening = currentListening + (listeningWeight * improvementFactor);
        account.setListeningProficiency(Math.max(0.0, Math.min(1.0, newListening)));
    }
    
    /**
     * @deprecated Sử dụng processSessionResult() thay thế
     * Phương thức này vẫn được giữ lại để backward compatibility
     * Sẽ được gỡ bỏ trong phiên bản tương lai
     */
    @Deprecated
    @Transactional
    public void processLessonResult(Long accountId, Long lessonId, boolean isPassed) {
        // Lấy Account và Lesson
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));
        
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + lessonId));

        // Khởi tạo giá trị mặc định nếu null
        int userElo = account.getEloRating() != null ? account.getEloRating() : 1500;
        int lessonDifficulty = lesson.getDifficultyRating() != null 
                ? lesson.getDifficultyRating() 
                : 1500;

        // =================================================================
        // PHẦN 1: CẬP NHẬT ELO RATING
        // =================================================================
        // Coi User và Lesson là 2 đối thủ trong trận đấu
        // Nếu User pass: User thắng (actualScore = 1.0), Lesson thua (actualScore = 0.0)
        // Nếu User fail: User thua (actualScore = 0.0), Lesson thắng (actualScore = 1.0)

        double userActualScore = isPassed ? 1.0 : 0.0;
        double lessonActualScore = isPassed ? 0.0 : 1.0;

        // Cập nhật Elo Rating cho User
        int newUserElo = HybridMathUtils.calculateNewElo(userElo, lessonDifficulty, userActualScore);
        account.setEloRating(newUserElo);

        // Cập nhật Difficulty Rating cho Lesson
        int newLessonDifficulty = HybridMathUtils.calculateNewElo(
                lessonDifficulty, 
                userElo, 
                lessonActualScore
        );
        lesson.setDifficultyRating(newLessonDifficulty);


        double grammarWeight = lesson.getGrammarWeight() != null 
                ? lesson.getGrammarWeight() 
                : 0.33;
        double vocabWeight = lesson.getVocabWeight() != null 
                ? lesson.getVocabWeight() 
                : 0.33;
        double listeningWeight = lesson.getListeningWeight() != null 
                ? lesson.getListeningWeight() 
                : 0.34;

        // Hệ số thay đổi proficiency (có thể điều chỉnh)
        // Khi đúng: tăng proficiency
        // Khi sai: giảm proficiency (với hệ số nhỏ hơn để tránh giảm quá nhanh)
        double improvementFactor = isPassed ? 0.05 : -0.02; // Giảm ít hơn khi sai

        // Cập nhật Grammar Proficiency
        double currentGrammar = account.getGrammarProficiency() != null 
                ? account.getGrammarProficiency() 
                : 0.0;
        double newGrammar = currentGrammar + (grammarWeight * improvementFactor);
        account.setGrammarProficiency(Math.max(0.0, Math.min(1.0, newGrammar))); // Giới hạn trong [0.0, 1.0]

        // Cập nhật Vocab Proficiency
        double currentVocab = account.getVocabProficiency() != null 
                ? account.getVocabProficiency() 
                : 0.0;
        double newVocab = currentVocab + (vocabWeight * improvementFactor);
        account.setVocabProficiency(Math.max(0.0, Math.min(1.0, newVocab)));

        // Cập nhật Listening Proficiency
        double currentListening = account.getListeningProficiency() != null 
                ? account.getListeningProficiency() 
                : 0.0;
        double newListening = currentListening + (listeningWeight * improvementFactor);
        account.setListeningProficiency(Math.max(0.0, Math.min(1.0, newListening)));

        // Lưu tất cả thay đổi xuống database
        accountRepository.save(account);
        lessonRepository.save(lesson);
    }

    @Transactional
    public void processTestResult(Long accountId, Long testId, double scorePercentage) {
        // Lấy Account và Test
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + accountId));
        
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("Test not found with id: " + testId));

        // Khởi tạo giá trị mặc định nếu null
        int userElo = account.getEloRating() != null ? account.getEloRating() : 1500;
        int testDifficulty = test.getDifficultyRating() != null 
                ? test.getDifficultyRating() 
                : 1500;

        // =================================================================
        // PHẦN 1: CẬP NHẬT ELO RATING DỰA TRÊN ĐIỂM SỐ
        // =================================================================
        // Coi User và Test là 2 đối thủ trong trận đấu
        // Score percentage (0-100) được chuyển thành actualScore (0.0-1.0)
        // Nếu điểm >= 60%: coi như User thắng một phần
        // Nếu điểm < 60%: coi như User thua
        
        double actualScore = scorePercentage / 100.0; // Chuyển từ 0-100 thành 0.0-1.0
        double testActualScore = 1.0 - actualScore; // Ngược lại với user

        // Cập nhật Elo Rating cho User
        int newUserElo = HybridMathUtils.calculateNewElo(userElo, testDifficulty, actualScore);
        account.setEloRating(newUserElo);

        // Cập nhật Difficulty Rating cho Test
        int newTestDifficulty = HybridMathUtils.calculateNewElo(
                testDifficulty, 
                userElo, 
                testActualScore
        );
        test.setDifficultyRating(newTestDifficulty);

        // =================================================================
        // PHẦN 2: CẬP NHẬT PROFICIENCY DỰA TRÊN ĐIỂM SỐ
        // =================================================================
        // Test thường cân bằng giữa các kỹ năng, nên dùng trọng số đều
        double grammarWeight = 0.33;
        double vocabWeight = 0.33;
        double listeningWeight = 0.34;

        // Hệ số thay đổi proficiency dựa trên điểm số
        // Điểm càng cao thì cải thiện càng nhiều
        // Điểm thấp thì giảm ít hơn để tránh giảm quá nhanh
        double improvementFactor = (scorePercentage / 100.0 - 0.5) * 0.1; // -0.05 đến +0.05

        // Cập nhật Grammar Proficiency
        double currentGrammar = account.getGrammarProficiency() != null 
                ? account.getGrammarProficiency() 
                : 0.0;
        double newGrammar = currentGrammar + (grammarWeight * improvementFactor);
        account.setGrammarProficiency(Math.max(0.0, Math.min(1.0, newGrammar)));

        // Cập nhật Vocab Proficiency
        double currentVocab = account.getVocabProficiency() != null 
                ? account.getVocabProficiency() 
                : 0.0;
        double newVocab = currentVocab + (vocabWeight * improvementFactor);
        account.setVocabProficiency(Math.max(0.0, Math.min(1.0, newVocab)));

        // Cập nhật Listening Proficiency
        double currentListening = account.getListeningProficiency() != null 
                ? account.getListeningProficiency() 
                : 0.0;
        double newListening = currentListening + (listeningWeight * improvementFactor);
        account.setListeningProficiency(Math.max(0.0, Math.min(1.0, newListening)));

        // Lưu tất cả thay đổi xuống database
        accountRepository.save(account);
        testRepository.save(test);
    }

    public static class LessonWithSimilarity {
        public Lesson lesson;
        public double similarity;

        public LessonWithSimilarity(Lesson lesson, double similarity) {
            this.lesson = lesson;
            this.similarity = similarity;
        }
    }
}

