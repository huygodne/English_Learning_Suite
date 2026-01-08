package com.ptit.englishlearningsuite.service;

import com.ptit.englishlearningsuite.dto.*;
import com.ptit.englishlearningsuite.entity.*;
import com.ptit.englishlearningsuite.repository.AccountRepository;
import com.ptit.englishlearningsuite.repository.ClassroomRepository;
import com.ptit.englishlearningsuite.repository.QuestionRepository;
import com.ptit.englishlearningsuite.repository.TestProgressRepository;
import com.ptit.englishlearningsuite.repository.TestRepository;
import com.ptit.englishlearningsuite.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import com.ptit.englishlearningsuite.dto.TestDetailDTO;
import com.ptit.englishlearningsuite.dto.QuestionDTO;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TestService {

    private static final Set<String> SUPPORTED_QUESTION_TYPES = Set.of("MULTIPLE_CHOICE", "SINGLE_CHOICE");

    @Autowired
    private TestRepository testRepository;

    @Autowired
    private QuestionRepository questionRepository;
    
    @Autowired
    private ClassroomRepository classroomRepository;

    @Autowired
    private AccountRepository accountRepository; // Thêm AccountRepository

    @Autowired
    private TestProgressRepository testProgressRepository;
    
    @Autowired
    private com.ptit.englishlearningsuite.service.RecommendationService recommendationService;

    public List<TestSummaryDTO> getAllTests() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long accountId = null;
        
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            Account account = accountRepository.findByUsername(username).orElse(null);
            if (account != null) {
                accountId = account.getId();
            }
        }
        
        List<Test> tests;
        if (accountId != null) {
            tests = testRepository.findAccessibleTests(accountId);
        } else {
            tests = testRepository.findAll().stream()
                    .filter(test -> test.getIsPrivate() == null || !test.getIsPrivate())
                    .collect(Collectors.toList());
        }
        
        return tests.stream()
                .map(this::convertToSummaryDto)
                .collect(Collectors.toList());
    }

    public TestDetailDTO getTestById(Long id) {
        Test test = testRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra với ID: " + id));
        boolean showAnswers = false;
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated()) {
                String role = auth.getAuthorities().stream().findFirst().get().getAuthority();
                if (role.contains("ROLE_ADMIN") || role.contains("ROLE_TEACHER")) {
                    showAnswers = true;
                }
            }
        } catch (Exception e) {
            showAnswers = false;
        }

        return convertToDetailDto(test, showAnswers);
    }

    @Transactional
    public int submitTest(TestSubmissionDTO submission) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = authentication.getName();

        Account account = accountRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng: " + currentUsername));

        Test test = testRepository.findById(submission.getTestId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));

        int score = 0;
        List<Question> questions = questionRepository.findAllById(
                submission.getAnswers().stream().map(AnswerSubmissionDTO::getQuestionId).distinct().toList()
        );

        Map<Long, List<Long>> answersByQuestion = submission.getAnswers().stream()
                .collect(Collectors.groupingBy(
                        AnswerSubmissionDTO::getQuestionId,
                        Collectors.mapping(AnswerSubmissionDTO::getSelectedOptionId, Collectors.toList())
                ));


        for (Question question : questions) {
            List<Long> userSelectedOptions = answersByQuestion.getOrDefault(question.getId(), List.of());
            
            List<Long> correctOptionIds = question.getAnswerOptions().stream()
                    .filter(AnswerOption::isCorrect)
                    .map(AnswerOption::getId)
                    .sorted()
                    .collect(Collectors.toList());

            boolean isCorrect = false;
            
            if ("MULTIPLE_CHOICE".equals(question.getQuestionType())) {
                List<Long> sortedUserOptions = userSelectedOptions.stream().sorted().collect(Collectors.toList());
                if (sortedUserOptions.size() == correctOptionIds.size() && 
                    sortedUserOptions.equals(correctOptionIds)) {
                    isCorrect = true;
                }
            } else {
                if (userSelectedOptions.size() == 1 &&
                    correctOptionIds.contains(userSelectedOptions.get(0))) {
                    isCorrect = true;
                }
            }
            
            if (isCorrect) {
                score++;
            }
        }
        
        int totalQuestions = questions.size();
        if (totalQuestions == 0) {
            return 0;
        }


        TestProgress progress = testProgressRepository.findByAccountAndTest(account, test)
                .orElse(new TestProgress());

        progress.setAccount(account);
        progress.setTest(test);
        int scorePercentage = Math.min((score * 100) / totalQuestions, 100);
        progress.setScore(scorePercentage);

        progress.setTimeSpentSeconds(submission.getTimeSpentSeconds());
        progress.setCompletedAt(java.time.LocalDateTime.now());

        testProgressRepository.save(progress);

        recommendationService.processTestResult(account.getId(), test.getId(), scorePercentage);

        return scorePercentage;
    }


    private TestDetailDTO convertToDetailDto(Test test, boolean showAnswers) {
        TestDetailDTO dto = new TestDetailDTO();
        dto.setId(test.getId());
        dto.setName(test.getName());
        dto.setLevel(test.getLevel());
        dto.setAudioUrl(test.getAudioUrl());
        dto.setIsPrivate(test.getIsPrivate());
        if (test.getTeacher() != null) {
            dto.setTeacherName(test.getTeacher().getFullName());
        }

        dto.setQuestions(test.getQuestions().stream()
                .filter(question -> SUPPORTED_QUESTION_TYPES.contains(question.getQuestionType()))
                .sorted(Comparator.comparing(Question::getId))
                .map(q -> convertQuestionToDto(q, showAnswers))
                .collect(Collectors.toList()));
        return dto;
    }

    private QuestionDTO convertQuestionToDto(Question question, boolean showAnswers) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(question.getId());
        dto.setQuestionText(question.getQuestionText());
        dto.setQuestionType(question.getQuestionType());
        dto.setImageUrl(question.getImageUrl());

        dto.setAnswerOptions(question.getAnswerOptions().stream()
                .sorted(Comparator.comparing(AnswerOption::getId))
                .map(a -> convertAnswerOptionToDto(a, showAnswers))
                .collect(Collectors.toList()));
        return dto;
    }

    private AnswerOptionDTO convertAnswerOptionToDto(AnswerOption option, boolean showAnswers) {
        AnswerOptionDTO dto = new AnswerOptionDTO();
        dto.setId(option.getId());
        dto.setOptionText(option.getOptionText());

        if (showAnswers) {
            dto.setCorrect(option.isCorrect());
        } else {
            dto.setCorrect(false);
        }

        return dto;
    }

    private TestSummaryDTO convertToSummaryDto(Test test) {
        TestSummaryDTO dto = new TestSummaryDTO();
        dto.setId(test.getId());
        dto.setName(test.getName());
        dto.setLevel(test.getLevel());
        dto.setIsPrivate(test.getIsPrivate());
        if (test.getTeacher() != null) {
            dto.setTeacherName(test.getTeacher().getFullName());
        }
        return dto;
    }

    @Transactional
    public Test createTest(TestRequestDTO req) {
        // Validate tên bài kiểm tra
        if (req.getName() == null || req.getName().trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập tên bài kiểm tra");
        }
        
        // Validate phải có ít nhất 1 câu hỏi
        if (req.getQuestions() == null || req.getQuestions().isEmpty()) {
            throw new RuntimeException("Vui lòng thêm ít nhất một câu hỏi");
        }
        
        Account currentAccount = null;
        try {
            currentAccount = SecurityUtils.getAuthenticatedAccount();
        } catch (RuntimeException e) {
        }

        Test test = new Test();
        test.setName(req.getName());
        test.setLevel(req.getLevel());
        test.setAudioUrl(req.getAudioUrl());

        if (currentAccount != null) {
            String role = currentAccount.getRole() != null ? currentAccount.getRole().toUpperCase().trim() : "USER";
            if ("TEACHER".equals(role)) {
                test.setTeacher(currentAccount);
                test.setIsPrivate(true);
            } else if ("ADMIN".equals(role)) {
                test.setTeacher(null);
                test.setIsPrivate(req.getIsPrivate() != null ? req.getIsPrivate() : false);
            } else {
                test.setIsPrivate(false);
            }
        } else {
            test.setTeacher(null);
            test.setIsPrivate(false);
        }
        
        if (req.getClassroomId() != null) {
            Classroom classroom = classroomRepository.findById(req.getClassroomId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy lớp học có ID: " + req.getClassroomId()));
            if (currentAccount != null && classroom.getTeacher() != null) {
                if (!classroom.getTeacher().getId().equals(currentAccount.getId()) && 
                    !"ADMIN".equalsIgnoreCase(currentAccount.getRole())) {
                    throw new RuntimeException("Bạn không có quyền giao bài kiểm tra cho lớp học này");
                }
            }
            test.setClassroom(classroom);
        }

        Test savedTest = testRepository.save(test);
        
//        System.out.println("createTest - Saved test: ID=" + savedTest.getId() +
//            ", Name=" + savedTest.getName() +
//            ", isPrivate=" + savedTest.getIsPrivate() +
//            ", Teacher=" + (savedTest.getTeacher() != null ? savedTest.getTeacher().getId() + " (" + savedTest.getTeacher().getUsername() + ")" : "NULL"));

        if (req.getQuestions() != null) {
            int questionIndex = 0;
            for (TestRequestDTO.QuestionRequestDTO qDto : req.getQuestions()) {
                questionIndex++;
                
                // Validate questionText
                if (qDto.getQuestionText() == null || qDto.getQuestionText().trim().isEmpty()) {
                    throw new RuntimeException("Câu hỏi thứ " + questionIndex + ": Vui lòng nhập nội dung câu hỏi");
                }
                
                // Validate answerOptions
                if (qDto.getAnswerOptions() == null || qDto.getAnswerOptions().isEmpty()) {
                    throw new RuntimeException("Câu hỏi thứ " + questionIndex + ": Vui lòng thêm ít nhất một đáp án");
                }
                
                if (qDto.getAnswerOptions().size() < 2) {
                    throw new RuntimeException("Câu hỏi thứ " + questionIndex + ": Vui lòng thêm ít nhất 2 đáp án");
                }
                
                Question q = new Question();
                q.setTest(savedTest);
                q.setQuestionText(qDto.getQuestionText());
                q.setQuestionType(qDto.getQuestionType());
                q.setImageUrl(qDto.getImageUrl());

                if (q.getAnswerOptions() == null) {
                    q.setAnswerOptions(new HashSet<>());
                }

                int optionIndex = 0;
                for (AnswerOptionDTO aDto : qDto.getAnswerOptions()) {
                    optionIndex++;
                    // Validate optionText
                    if (aDto.getOptionText() == null || aDto.getOptionText().trim().isEmpty()) {
                        throw new RuntimeException("Câu hỏi thứ " + questionIndex + ", đáp án thứ " + optionIndex + ": Vui lòng nhập nội dung đáp án");
                    }
                    
                    AnswerOption a = new AnswerOption();
                    a.setQuestion(q);
                    a.setOptionText(aDto.getOptionText());
                    a.setCorrect(aDto.isCorrect());

                    q.getAnswerOptions().add(a);
                }
                
                // Validate có ít nhất 1 đáp án đúng (validateQuestion sẽ kiểm tra chi tiết hơn)
                long correctCount = q.getAnswerOptions().stream()
                        .filter(AnswerOption::isCorrect)
                        .count();
                if (correctCount == 0) {
                    throw new RuntimeException("Câu hỏi thứ " + questionIndex + ": Vui lòng chọn ít nhất một đáp án đúng");
                }

                validateQuestion(q);

                questionRepository.save(q);
            }
        }
        return savedTest;
    }

    @Transactional
    public Test updateTest(Long id, TestRequestDTO req) {
        // Validate tên bài kiểm tra
        if (req.getName() == null || req.getName().trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập tên bài kiểm tra");
        }
        
        // Validate phải có ít nhất 1 câu hỏi
        if (req.getQuestions() == null || req.getQuestions().isEmpty()) {
            throw new RuntimeException("Vui lòng thêm ít nhất một câu hỏi");
        }
        
        Test test = testRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra với ID: " + id));

        test.setName(req.getName());
        test.setLevel(req.getLevel());
        if (req.getAudioUrl() != null && !req.getAudioUrl().isEmpty()) {
            test.setAudioUrl(req.getAudioUrl());
        }
        
        if (req.getClassroomId() != null) {
            Classroom classroom = classroomRepository.findById(req.getClassroomId())
                    .orElseThrow(() -> new RuntimeException("Classroom not found with id: " + req.getClassroomId()));
            Account currentAccount = SecurityUtils.getAuthenticatedAccount();
            if (currentAccount != null && classroom.getTeacher() != null) {
                if (!classroom.getTeacher().getId().equals(currentAccount.getId()) && 
                    !"ADMIN".equalsIgnoreCase(currentAccount.getRole())) {
                    throw new RuntimeException("Bạn không có quyền giao bài kiểm tra cho lớp học này.");
                }
            }
            test.setClassroom(classroom);
        } else {
        }

        if (req.getQuestions() != null) {
            test.getQuestions().clear();

            int questionIndex = 0;
            for (TestRequestDTO.QuestionRequestDTO qDto : req.getQuestions()) {
                questionIndex++;
                
                // Validate questionText
                if (qDto.getQuestionText() == null || qDto.getQuestionText().trim().isEmpty()) {
                    throw new RuntimeException("Câu hỏi thứ " + questionIndex + ": Vui lòng nhập nội dung câu hỏi");
                }
                
                // Validate answerOptions
                if (qDto.getAnswerOptions() == null || qDto.getAnswerOptions().isEmpty()) {
                    throw new RuntimeException("Câu hỏi thứ " + questionIndex + ": Vui lòng thêm ít nhất một đáp án");
                }
                
                if (qDto.getAnswerOptions().size() < 2) {
                    throw new RuntimeException("Câu hỏi thứ " + questionIndex + ": Vui lòng thêm ít nhất 2 đáp án");
                }
                
                Question q = new Question();
                q.setTest(test);
                q.setQuestionText(qDto.getQuestionText());
                q.setQuestionType(qDto.getQuestionType());
                q.setImageUrl(qDto.getImageUrl());

                if (q.getAnswerOptions() == null) {
                    q.setAnswerOptions(new HashSet<>());
                }

                int optionIndex = 0;
                for (AnswerOptionDTO aDto : qDto.getAnswerOptions()) {
                    optionIndex++;
                    // Validate optionText
                    if (aDto.getOptionText() == null || aDto.getOptionText().trim().isEmpty()) {
                        throw new RuntimeException("Câu hỏi thứ " + questionIndex + ", đáp án thứ " + optionIndex + ": Vui lòng nhập nội dung đáp án");
                    }
                    
                    AnswerOption a = new AnswerOption();
                    a.setQuestion(q);
                    a.setOptionText(aDto.getOptionText());
                    a.setCorrect(aDto.isCorrect());

                    q.getAnswerOptions().add(a);
                }
                
                // Validate có ít nhất 1 đáp án đúng (validateQuestion sẽ kiểm tra chi tiết hơn)
                long correctCount = q.getAnswerOptions().stream()
                        .filter(AnswerOption::isCorrect)
                        .count();
                if (correctCount == 0) {
                    throw new RuntimeException("Câu hỏi thứ " + questionIndex + ": Vui lòng chọn ít nhất một đáp án đúng");
                }

                validateQuestion(q);

                test.getQuestions().add(q);
            }
        }

        return testRepository.save(test);
    }

    public void deleteTest(Long id) {
        testRepository.deleteById(id);
    }

    private void validateQuestion(Question question) {
        if (question.getAnswerOptions() == null || question.getAnswerOptions().isEmpty()) {
            throw new RuntimeException("Lỗi: Câu hỏi '" + question.getQuestionText() + "' chưa có đáp án nào. Vui lòng thêm ít nhất một đáp án.");
        }

        long correctCount = question.getAnswerOptions().stream()
                .filter(AnswerOption::isCorrect)
                .count();

        String type = question.getQuestionType();

        if ("SINGLE_CHOICE".equalsIgnoreCase(type)) {
            if (correctCount != 1) {
                throw new RuntimeException("Lỗi: Câu hỏi '" + question.getQuestionText() + "' là Single Choice nhưng có " + correctCount + " đáp án đúng. Vui lòng chọn duy nhất 1 đáp án đúng.");
            }
        } else if ("MULTIPLE_CHOICE".equalsIgnoreCase(type)) {
            if (correctCount < 1) {
                throw new RuntimeException("Lỗi: Câu hỏi '" + question.getQuestionText() + "' là Multiple Choice nhưng chưa có đáp án đúng nào.");
            }
        } else {
            if (!SUPPORTED_QUESTION_TYPES.contains(type)) {
                throw new RuntimeException("Lỗi: Loại câu hỏi '" + type + "' không được hỗ trợ.");
            }
        }
    }
}