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
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản với ID: " + accountId));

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
                    double[] lessonVector = createLessonVector(lesson);
                    
                    double similarity = HybridMathUtils.calculateCosineSimilarity(
                            userNeedsVector, 
                            lessonVector
                    );
                    
                    return new LessonWithSimilarity(lesson, similarity);
                })
                .sorted((a, b) -> Double.compare(b.similarity, a.similarity)) // Sắp xếp giảm dần
                .collect(Collectors.toList());

        return lessonsWithSimilarity.stream()
                .limit(5)
                .map(lws -> lws.lesson)
                .collect(Collectors.toList());
    }


    @Transactional(readOnly = true)
    public List<LessonWithSimilarity> getRecommendedLessonsWithSimilarity(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản với ID: " + accountId));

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

        allActiveLessons = allActiveLessons.stream()
                .filter(lesson -> !learnedLessonIds.contains(lesson.getId()))
                .collect(Collectors.toList());

        List<Lesson> filteredLessons = allActiveLessons.stream()
                .filter(lesson -> {
                    int lessonDifficulty = lesson.getDifficultyRating() != null 
                            ? lesson.getDifficultyRating() 
                            : 1500;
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
                    double[] lessonVector = createLessonVector(lesson);
                    double similarity = HybridMathUtils.calculateCosineSimilarity(
                            userNeedsVector, 
                            lessonVector
                    );
                    return new LessonWithSimilarity(lesson, similarity);
                })
                .sorted((a, b) -> Double.compare(b.similarity, a.similarity))
                .collect(Collectors.toList());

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

        grammarWeight = Math.max(0.0, Math.min(1.0, grammarWeight));
        vocabWeight = Math.max(0.0, Math.min(1.0, vocabWeight));
        listeningWeight = Math.max(0.0, Math.min(1.0, listeningWeight));

        return new double[]{grammarWeight, vocabWeight, listeningWeight};
    }

    @Transactional
    public void processSessionResult(LessonSessionResult sessionResult) {
        if (sessionResult == null) {
            throw new IllegalArgumentException("LessonSessionResult không được phép là null");
        }
        
        Account account = accountRepository.findById(sessionResult.getUserId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản với ID: " + sessionResult.getUserId()));
        
        Lesson lesson = lessonRepository.findById(sessionResult.getLessonId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài học với ID: " + sessionResult.getLessonId()));
        
        double actualScore = sessionResult.getActualScore();
        
        int userElo = account.getEloRating() != null ? account.getEloRating() : 1500;
        int lessonDifficulty = lesson.getDifficultyRating() != null 
                ? lesson.getDifficultyRating() 
                : 1500;
        
        double expectedScore = HybridMathUtils.calculateExpectedScore(userElo, lessonDifficulty);
        int newUserElo = HybridMathUtils.calculateNewElo(userElo, lessonDifficulty, actualScore);
        account.setEloRating(newUserElo);
        
        updateProficiency(account, lesson, actualScore);
        
        lesson.setTotalAttempts(lesson.getTotalAttempts() + 1);
        lesson.setTotalCorrectAnswers(
            lesson.getTotalCorrectAnswers() + sessionResult.getCorrectAnswers()
        );
        
        accountRepository.save(account);
        lessonRepository.save(lesson);
    }
    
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
        
        double improvementFactor = (actualScore - 0.5) * 0.1; // -0.05 đến +0.05
        
        double currentGrammar = account.getGrammarProficiency() != null
                ? account.getGrammarProficiency() 
                : 0.0;
        double newGrammar = currentGrammar + (grammarWeight * improvementFactor);
        account.setGrammarProficiency(Math.max(0.0, Math.min(1.0, newGrammar)));
        
        double currentVocab = account.getVocabProficiency() != null
                ? account.getVocabProficiency() 
                : 0.0;
        double newVocab = currentVocab + (vocabWeight * improvementFactor);
        account.setVocabProficiency(Math.max(0.0, Math.min(1.0, newVocab)));
        
        double currentListening = account.getListeningProficiency() != null
                ? account.getListeningProficiency() 
                : 0.0;
        double newListening = currentListening + (listeningWeight * improvementFactor);
        account.setListeningProficiency(Math.max(0.0, Math.min(1.0, newListening)));
    }
    
    @Deprecated
    @Transactional
    public void processLessonResult(Long accountId, Long lessonId, boolean isPassed) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản với ID: " + accountId));
        
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài học với ID: " + lessonId));

        int userElo = account.getEloRating() != null ? account.getEloRating() : 1500;
        int lessonDifficulty = lesson.getDifficultyRating() != null 
                ? lesson.getDifficultyRating() 
                : 1500;

        double userActualScore = isPassed ? 1.0 : 0.0;
        double lessonActualScore = isPassed ? 0.0 : 1.0;

        int newUserElo = HybridMathUtils.calculateNewElo(userElo, lessonDifficulty, userActualScore);
        account.setEloRating(newUserElo);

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

        double improvementFactor = isPassed ? 0.05 : -0.02; // Giảm ít hơn khi sai

        double currentGrammar = account.getGrammarProficiency() != null
                ? account.getGrammarProficiency() 
                : 0.0;
        double newGrammar = currentGrammar + (grammarWeight * improvementFactor);
        account.setGrammarProficiency(Math.max(0.0, Math.min(1.0, newGrammar))); // Giới hạn trong [0.0, 1.0]

        double currentVocab = account.getVocabProficiency() != null
                ? account.getVocabProficiency() 
                : 0.0;
        double newVocab = currentVocab + (vocabWeight * improvementFactor);
        account.setVocabProficiency(Math.max(0.0, Math.min(1.0, newVocab)));

        double currentListening = account.getListeningProficiency() != null
                ? account.getListeningProficiency() 
                : 0.0;
        double newListening = currentListening + (listeningWeight * improvementFactor);
        account.setListeningProficiency(Math.max(0.0, Math.min(1.0, newListening)));

        accountRepository.save(account);
        lessonRepository.save(lesson);
    }

    @Transactional
    public void processTestResult(Long accountId, Long testId, double scorePercentage) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản với ID: " + accountId));
        
        Test test = testRepository.findById(testId)
                .orElseThrow(() -> new RuntimeException("Test not found with id: " + testId));

        int userElo = account.getEloRating() != null ? account.getEloRating() : 1500;
        int testDifficulty = test.getDifficultyRating() != null 
                ? test.getDifficultyRating() 
                : 1500;


        double actualScore = scorePercentage / 100.0;
        double testActualScore = 1.0 - actualScore;

        int newUserElo = HybridMathUtils.calculateNewElo(userElo, testDifficulty, actualScore);
        account.setEloRating(newUserElo);

        int newTestDifficulty = HybridMathUtils.calculateNewElo(
                testDifficulty, 
                userElo, 
                testActualScore
        );
        test.setDifficultyRating(newTestDifficulty);

        double grammarWeight = 0.33;
        double vocabWeight = 0.33;
        double listeningWeight = 0.34;

        double improvementFactor = (scorePercentage / 100.0 - 0.5) * 0.1; // -0.05 đến +0.05

        double currentGrammar = account.getGrammarProficiency() != null
                ? account.getGrammarProficiency() 
                : 0.0;
        double newGrammar = currentGrammar + (grammarWeight * improvementFactor);
        account.setGrammarProficiency(Math.max(0.0, Math.min(1.0, newGrammar)));

        double currentVocab = account.getVocabProficiency() != null
                ? account.getVocabProficiency() 
                : 0.0;
        double newVocab = currentVocab + (vocabWeight * improvementFactor);
        account.setVocabProficiency(Math.max(0.0, Math.min(1.0, newVocab)));

        double currentListening = account.getListeningProficiency() != null
                ? account.getListeningProficiency() 
                : 0.0;
        double newListening = currentListening + (listeningWeight * improvementFactor);
        account.setListeningProficiency(Math.max(0.0, Math.min(1.0, newListening)));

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

