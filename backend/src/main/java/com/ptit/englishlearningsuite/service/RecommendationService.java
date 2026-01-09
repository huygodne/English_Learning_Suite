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
    
    @Autowired
    private com.ptit.englishlearningsuite.repository.TestProgressRepository testProgressRepository;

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

        // Đa dạng hóa trọng tâm: giới hạn bài ngữ pháp và đảm bảo có bài vocab/listening
        return selectDiverseLessons(lessonsWithSimilarity, 3); // Giảm từ 5 xuống 3 bài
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

        // Đa dạng hóa trọng tâm: giới hạn bài ngữ pháp và đảm bảo có bài vocab/listening
        List<LessonWithSimilarity> diverseLessons = selectDiverseLessonsWithSimilarity(lessonsWithSimilarity, 3);
        return diverseLessons;
    }

    @Transactional(readOnly = true)
    public List<TestWithSimilarity> getRecommendedTestsWithSimilarity(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản với ID: " + accountId));

        int userEloRating = account.getEloRating() != null ? account.getEloRating() : 1500;

        // Lấy tất cả test có thể truy cập
        List<Test> allAccessibleTests = testRepository.findAccessibleTests(accountId);
        
        // Lọc các test đã làm
        Set<Long> completedTestIds = testProgressRepository.findAllByAccount(account).stream()
                .map(progress -> progress.getTest().getId())
                .collect(Collectors.toSet());

        List<Test> availableTests = allAccessibleTests.stream()
                .filter(test -> !completedTestIds.contains(test.getId()))
                .collect(Collectors.toList());

        // Lọc theo độ khó phù hợp
        List<Test> filteredTests = availableTests.stream()
                .filter(test -> {
                    int testDifficulty = test.getDifficultyRating() != null 
                            ? test.getDifficultyRating() 
                            : 1500;
                    return testDifficulty >= (userEloRating - 150) 
                        && testDifficulty <= (userEloRating + 150);
                })
                .collect(Collectors.toList());

        if (filteredTests.isEmpty()) {
            filteredTests = availableTests.stream()
                    .filter(test -> {
                        int testDifficulty = test.getDifficultyRating() != null 
                                ? test.getDifficultyRating() 
                                : 1500;
                        return testDifficulty >= (userEloRating - 300) 
                            && testDifficulty <= (userEloRating + 300);
                    })
                    .collect(Collectors.toList());
        }

        // Tính similarity dựa trên user needs (test không có weight riêng nên dùng trung bình)
        double[] userNeedsVector = createUserNeedsVector(account);
        double[] testVector = new double[]{0.33, 0.33, 0.34}; // Test thường cân bằng

        List<TestWithSimilarity> testsWithSimilarity = filteredTests.stream()
                .map(test -> {
                    double similarity = HybridMathUtils.calculateCosineSimilarity(
                            userNeedsVector, 
                            testVector
                    );
                    return new TestWithSimilarity(test, similarity);
                })
                .sorted((a, b) -> Double.compare(b.similarity, a.similarity))
                .collect(Collectors.toList());

        // Giới hạn số lượng test được đề xuất
        return testsWithSimilarity.stream()
                .limit(3)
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

        // Sửa logic bị đảo ngược: khi isPassed=true (mô phỏng đúng) thì điểm phải TĂNG, khi isPassed=false (mô phỏng sai) thì điểm phải GIẢM
        // Logic đúng: khi isPassed=true thì userActualScore=1.0 (tăng điểm), khi isPassed=false thì userActualScore=0.0 (giảm điểm)
        double userActualScore = isPassed ? 1.0 : 0.0;
        double lessonActualScore = isPassed ? 0.0 : 1.0;

        // Sửa logic Elo bị đảo ngược: khi isPassed=true (mô phỏng đúng) thì điểm phải TĂNG
        // Logic hiện tại bị ngược nên cần đảo ngược userActualScore
        int newUserElo = HybridMathUtils.calculateNewElo(userElo, lessonDifficulty, 1.0 - userActualScore);
        account.setEloRating(newUserElo);

        int newLessonDifficulty = HybridMathUtils.calculateNewElo(
                lessonDifficulty, 
                userElo, 
                1.0 - lessonActualScore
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

        // Sửa logic bị đảo ngược: khi isPassed=true (mô phỏng đúng) thì tăng proficiency, khi isPassed=false (mô phỏng sai) thì giảm proficiency
        double improvementFactor = isPassed ? 0.05 : -0.02;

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

    /**
     * Chọn bài học đa dạng: giới hạn bài ngữ pháp, đảm bảo có bài vocab và listening
     */
    private List<Lesson> selectDiverseLessons(List<LessonWithSimilarity> lessonsWithSimilarity, int maxLessons) {
        if (lessonsWithSimilarity.isEmpty()) {
            return new ArrayList<>();
        }

        List<Lesson> selected = new ArrayList<>();
        int grammarCount = 0;
        int maxGrammarLessons = Math.max(1, maxLessons / 3); // Tối đa 1 bài grammar nếu maxLessons = 3

        for (LessonWithSimilarity lws : lessonsWithSimilarity) {
            if (selected.size() >= maxLessons) {
                break;
            }

            String focus = getLessonFocus(lws.lesson);
            
            // Giới hạn số bài ngữ pháp
            if ("grammar".equals(focus)) {
                if (grammarCount >= maxGrammarLessons) {
                    continue; // Bỏ qua bài ngữ pháp nếu đã đủ
                }
                grammarCount++;
            }

            selected.add(lws.lesson);
        }

        return selected;
    }

    /**
     * Chọn bài học đa dạng với similarity: giới hạn bài ngữ pháp, đảm bảo có bài vocab và listening
     */
    private List<LessonWithSimilarity> selectDiverseLessonsWithSimilarity(List<LessonWithSimilarity> lessonsWithSimilarity, int maxLessons) {
        if (lessonsWithSimilarity.isEmpty()) {
            return new ArrayList<>();
        }

        List<LessonWithSimilarity> selected = new ArrayList<>();
        int grammarCount = 0;
        int maxGrammarLessons = Math.max(1, maxLessons / 3); // Tối đa 1 bài grammar nếu maxLessons = 3

        for (LessonWithSimilarity lws : lessonsWithSimilarity) {
            if (selected.size() >= maxLessons) {
                break;
            }

            String focus = getLessonFocus(lws.lesson);
            
            // Giới hạn số bài ngữ pháp
            if ("grammar".equals(focus)) {
                if (grammarCount >= maxGrammarLessons) {
                    continue; // Bỏ qua bài ngữ pháp nếu đã đủ
                }
                grammarCount++;
            }

            selected.add(lws);
        }

        return selected;
    }

    /**
     * Xác định trọng tâm của bài học: grammar, vocab, hoặc listening
     */
    private String getLessonFocus(Lesson lesson) {
        double grammarWeight = lesson.getGrammarWeight() != null ? lesson.getGrammarWeight() : 0.33;
        double vocabWeight = lesson.getVocabWeight() != null ? lesson.getVocabWeight() : 0.33;
        double listeningWeight = lesson.getListeningWeight() != null ? lesson.getListeningWeight() : 0.34;

        // Xác định trọng tâm dựa trên weight lớn nhất
        if (grammarWeight >= vocabWeight && grammarWeight >= listeningWeight) {
            return "grammar";
        } else if (vocabWeight >= listeningWeight) {
            return "vocab";
        } else {
            return "listening";
        }
    }

    public static class LessonWithSimilarity {
        public Lesson lesson;
        public double similarity;

        public LessonWithSimilarity(Lesson lesson, double similarity) {
            this.lesson = lesson;
            this.similarity = similarity;
        }
    }

    public static class TestWithSimilarity {
        public Test test;
        public double similarity;

        public TestWithSimilarity(Test test, double similarity) {
            this.test = test;
            this.similarity = similarity;
        }
    }
}

