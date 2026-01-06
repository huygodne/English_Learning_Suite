package com.ptit.englishlearningsuite.service;

import com.ptit.englishlearningsuite.dto.*;
import com.ptit.englishlearningsuite.entity.*;
import com.ptit.englishlearningsuite.repository.*;
import com.ptit.englishlearningsuite.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Collections;

@Service
public class LessonService {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private SentenceRepository sentenceRepository;

    @Autowired
    private VocabularyRepository vocabularyRepository;

    @Autowired
    private GrammarRepository grammarRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerOptionRepository answerOptionRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private RecommendationService recommendationService;
    
    @Autowired
    private ClassroomRepository classroomRepository;

    public List<LessonSummaryDTO> getAllLessons() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long accountId = null;
        
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            Account account = accountRepository.findByUsername(username).orElse(null);
            if (account != null) {
                accountId = account.getId();
            }
        }
        
        List<Lesson> lessons;
        if (accountId != null) {
            lessons = lessonRepository.findAccessibleLessons(accountId);
        } else {
            lessons = lessonRepository.findAll().stream()
                    .filter(lesson -> lesson.getIsPrivate() == null || !lesson.getIsPrivate())
                    .collect(Collectors.toList());
        }
        
        return lessons.stream()
                .map(this::convertToSummaryDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LessonDetailDTO getLessonById(Long id) {
        Lesson lesson = lessonRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + id));
        return convertToDetailDto(lesson);
    }


    private LessonSummaryDTO convertToSummaryDto(Lesson lesson) {
        LessonSummaryDTO dto = new LessonSummaryDTO();
        dto.setId(lesson.getId());
        dto.setLessonNumber(lesson.getLessonNumber());
        dto.setLevel(lesson.getLevel());
        dto.setName(lesson.getName());
        dto.setIsPrivate(lesson.getIsPrivate());
        if (lesson.getTeacher() != null) {
            dto.setTeacherName(lesson.getTeacher().getFullName());
        }
        return dto;
    }

    private LessonDetailDTO convertToDetailDto(Lesson lesson) {
        LessonDetailDTO dto = new LessonDetailDTO();
        dto.setId(lesson.getId());
        dto.setLessonNumber(lesson.getLessonNumber());
        dto.setLevel(lesson.getLevel());
        dto.setName(lesson.getName());
        dto.setAudioUrl(lesson.getAudioUrl());
        dto.setIsPrivate(lesson.getIsPrivate());
        if (lesson.getTeacher() != null) {
            dto.setTeacherName(lesson.getTeacher().getFullName());
        }

        if (lesson.getVocabularies() != null) {
            dto.setVocabularies(lesson.getVocabularies().stream()
                    .map(this::convertVocabularyToDto).collect(Collectors.toSet()));
        } else {
            dto.setVocabularies(Collections.emptySet());
        }

        if (lesson.getGrammars() != null) {
            dto.setGrammars(lesson.getGrammars().stream()
                    .map(this::convertGrammarToDto).collect(Collectors.toSet()));
        } else {
            dto.setGrammars(Collections.emptySet());
        }

        if (lesson.getConversations() != null) {
            dto.setConversations(lesson.getConversations().stream()
                    .map(this::convertConversationToDto).collect(Collectors.toSet()));
        } else {
            dto.setConversations(Collections.emptySet());
        }

        if (lesson.getPracticeQuestions() != null) {
            dto.setPracticeQuestions(lesson.getPracticeQuestions().stream()
                    .map(this::convertToPracticeQuestionDto)
                    .collect(Collectors.toList()));
        } else {
            dto.setPracticeQuestions(Collections.emptyList());
        }

        return dto;
    }

    private VocabularyDTO convertVocabularyToDto(Vocabulary vocab) {
        VocabularyDTO dto = new VocabularyDTO();
        dto.setId(vocab.getId());
        dto.setWordEnglish(vocab.getWordEnglish());
        dto.setPhoneticSpelling(vocab.getPhoneticSpelling());
        dto.setVietnameseMeaning(vocab.getVietnameseMeaning());
        dto.setImageUrl(vocab.getImageUrl());
        dto.setAudioUrl(vocab.getAudioUrl());
        dto.setExampleSentenceEnglish(vocab.getExampleSentenceEnglish());
        dto.setExampleSentenceVietnamese(vocab.getExampleSentenceVietnamese());
        return dto;
    }

    private GrammarDTO convertGrammarToDto(Grammar grammar) {
        GrammarDTO dto = new GrammarDTO();
        dto.setId(grammar.getId());
        dto.setExplanationEnglish(grammar.getExplanationEnglish());
        dto.setExplanationVietnamese(grammar.getExplanationVietnamese());
        return dto;
    }

    private ConversationDTO convertConversationToDto(Conversation conv) {
        ConversationDTO dto = new ConversationDTO();
        dto.setId(conv.getId());
        dto.setTitle(conv.getTitle());
        dto.setAudioUrl(conv.getAudioUrl());
        dto.setSentences(conv.getSentences().stream()
                .map(this::convertSentenceToDto).collect(Collectors.toSet()));
        return dto;
    }

    private SentenceDTO convertSentenceToDto(Sentence sentence) {
        SentenceDTO dto = new SentenceDTO();
        dto.setId(sentence.getId());
        dto.setCharacterName(sentence.getCharacterName());
        dto.setTextEnglish(sentence.getTextEnglish());
        dto.setTextVietnamese(sentence.getTextVietnamese());
        return dto;
    }

    private PracticeQuestionDTO convertToPracticeQuestionDto(Question question) {
        PracticeQuestionDTO dto = new PracticeQuestionDTO();
        dto.setId(question.getId());
        dto.setQuestionText(question.getQuestionText());
        dto.setQuestionType(question.getQuestionType());
        dto.setImageUrl(question.getImageUrl());

        if (question.getAnswerOptions() != null) {
            List<OptionDTO> options = question.getAnswerOptions().stream()
                    .map(this::convertToOptionDto)
                    .collect(Collectors.toList());

            // Shuffle answer options for multiple-choice questions
            if ("MULTIPLE_CHOICE".equalsIgnoreCase(question.getQuestionType())) {
                Collections.shuffle(options);
            }

            dto.setOptions(options);
        } else {
            dto.setOptions(Collections.emptyList());
        }

        return dto;
    }

    private OptionDTO convertToOptionDto(AnswerOption option) {
        OptionDTO dto = new OptionDTO();
        dto.setId(option.getId());
        dto.setOptionText(option.getOptionText());
        // Note: isCorrect is intentionally NOT included to prevent cheating
        return dto;
    }

    @Transactional
    public Lesson createLesson(LessonRequestDTO req) {
        // Validate tên bài học
        if (req.getName() == null || req.getName().trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập tên bài học");
        }
        
        // Validate phải có ít nhất một trong: vocabularies, grammars, hoặc conversations
        boolean hasVocabularies = req.getVocabularies() != null && !req.getVocabularies().isEmpty();
        boolean hasGrammars = req.getGrammars() != null && !req.getGrammars().isEmpty();
        boolean hasConversations = req.getConversations() != null && !req.getConversations().isEmpty();
        
        if (!hasVocabularies && !hasGrammars && !hasConversations) {
            throw new RuntimeException("Vui lòng thêm ít nhất một trong: Từ vựng, Ngữ pháp, hoặc Hội thoại");
        }
        
        Account currentAccount = null;
        try {
            currentAccount = SecurityUtils.getAuthenticatedAccount();
        } catch (RuntimeException e) {
        }

        Lesson lesson = new Lesson();
        lesson.setName(req.getName());
        lesson.setLessonNumber(req.getLessonNumber());
        lesson.setLevel(req.getLevel());
        lesson.setAudioUrl(req.getAudioUrl());
        
        if (currentAccount != null) {
            String role = currentAccount.getRole() != null ? currentAccount.getRole().toUpperCase().trim() : "USER";
            if ("TEACHER".equals(role)) {
                lesson.setTeacher(currentAccount);
                lesson.setIsPrivate(true);
            } else if ("ADMIN".equals(role)) {
                lesson.setTeacher(null);
                lesson.setIsPrivate(req.getIsPrivate() != null ? req.getIsPrivate() : false);
            } else {
                lesson.setIsPrivate(false);
            }
        } else {
            lesson.setTeacher(null);
            lesson.setIsPrivate(false);
        }
        
        if (req.getClassroomId() != null) {
            Classroom classroom = classroomRepository.findById(req.getClassroomId())
                    .orElseThrow(() -> new RuntimeException("Classroom not found with id: " + req.getClassroomId()));
            // Kiểm tra quyền: chỉ giáo viên của lớp mới có thể gán bài học cho lớp đó
            if (currentAccount != null && classroom.getTeacher() != null) {
                if (!classroom.getTeacher().getId().equals(currentAccount.getId()) && 
                    !"ADMIN".equalsIgnoreCase(currentAccount.getRole())) {
                    throw new RuntimeException("You don't have permission to assign lessons to this classroom");
                }
            }
            lesson.setClassroom(classroom);
        }
        
        Lesson savedLesson = lessonRepository.save(lesson);
        
        System.out.println("createLesson - Saved lesson: ID=" + savedLesson.getId() +
            ", Name=" + savedLesson.getName() + 
            ", isPrivate=" + savedLesson.getIsPrivate() + 
            ", Teacher=" + (savedLesson.getTeacher() != null ? savedLesson.getTeacher().getId() + " (" + savedLesson.getTeacher().getUsername() + ")" : "NULL"));

        if (req.getVocabularies() != null) {
            int vocabIndex = 0;
            for (VocabularyDTO vDto : req.getVocabularies()) {
                vocabIndex++;
                // Validate từ vựng
                if (vDto.getWordEnglish() == null || vDto.getWordEnglish().trim().isEmpty()) {
                    throw new RuntimeException("Từ vựng thứ " + vocabIndex + ": Vui lòng nhập từ tiếng Anh");
                }
                if (vDto.getVietnameseMeaning() == null || vDto.getVietnameseMeaning().trim().isEmpty()) {
                    throw new RuntimeException("Từ vựng thứ " + vocabIndex + ": Vui lòng nhập nghĩa tiếng Việt");
                }
                
                Vocabulary v = new Vocabulary();
                v.setLesson(savedLesson);
                v.setWordEnglish(vDto.getWordEnglish());
                v.setPhoneticSpelling(vDto.getPhoneticSpelling());
                v.setVietnameseMeaning(vDto.getVietnameseMeaning());
                v.setExampleSentenceEnglish(vDto.getExampleSentenceEnglish());
                v.setExampleSentenceVietnamese(vDto.getExampleSentenceVietnamese());
                v.setImageUrl(vDto.getImageUrl());
                v.setAudioUrl(vDto.getAudioUrl());
                vocabularyRepository.save(v);
            }
        }

        if (req.getGrammars() != null) {
            int grammarIndex = 0;
            for (GrammarDTO gDto : req.getGrammars()) {
                grammarIndex++;
                // Validate ngữ pháp
                boolean hasEnglish = gDto.getExplanationEnglish() != null && !gDto.getExplanationEnglish().trim().isEmpty();
                boolean hasVietnamese = gDto.getExplanationVietnamese() != null && !gDto.getExplanationVietnamese().trim().isEmpty();
                if (!hasEnglish && !hasVietnamese) {
                    throw new RuntimeException("Ngữ pháp thứ " + grammarIndex + ": Vui lòng nhập giải thích bằng tiếng Anh hoặc tiếng Việt");
                }
                
                Grammar g = new Grammar();
                g.setLesson(savedLesson);
                g.setExplanationEnglish(gDto.getExplanationEnglish());
                g.setExplanationVietnamese(gDto.getExplanationVietnamese());
                grammarRepository.save(g);
            }
        }

        if (req.getConversations() != null) {
            int convIndex = 0;
            for (LessonRequestDTO.ConversationRequestDTO cDto : req.getConversations()) {
                convIndex++;
                // Validate hội thoại
                if (cDto.getTitle() == null || cDto.getTitle().trim().isEmpty()) {
                    throw new RuntimeException("Hội thoại thứ " + convIndex + ": Vui lòng nhập tiêu đề");
                }
                if (cDto.getSentences() == null || cDto.getSentences().isEmpty()) {
                    throw new RuntimeException("Hội thoại thứ " + convIndex + ": Vui lòng thêm ít nhất một câu");
                }
                
                Conversation conv = new Conversation();
                conv.setLesson(savedLesson);
                conv.setTitle(cDto.getTitle());
                conv.setAudioUrl(cDto.getAudioUrl());
                Conversation savedConv = conversationRepository.save(conv);

                int sentenceIndex = 0;
                for (LessonRequestDTO.SentenceRequestDTO sDto : cDto.getSentences()) {
                    sentenceIndex++;
                    // Validate câu
                    boolean hasEnglish = sDto.getTextEnglish() != null && !sDto.getTextEnglish().trim().isEmpty();
                    boolean hasVietnamese = sDto.getTextVietnamese() != null && !sDto.getTextVietnamese().trim().isEmpty();
                    if (!hasEnglish && !hasVietnamese) {
                        throw new RuntimeException("Hội thoại thứ " + convIndex + ", câu thứ " + sentenceIndex + ": Vui lòng nhập nội dung bằng tiếng Anh hoặc tiếng Việt");
                    }
                    
                    Sentence s = new Sentence();
                    s.setConversation(savedConv);
                    s.setCharacterName(sDto.getCharacterName());
                    s.setTextEnglish(sDto.getTextEnglish());
                    s.setTextVietnamese(sDto.getTextVietnamese());
                    sentenceRepository.save(s);
                }
            }
        }

        return savedLesson;
    }

    @Transactional
    public Lesson updateLesson(Long id, LessonRequestDTO req) {
        // Validate tên bài học
        if (req.getName() == null || req.getName().trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập tên bài học");
        }
        
        // Validate phải có ít nhất một trong: vocabularies, grammars, hoặc conversations
        boolean hasVocabularies = req.getVocabularies() != null && !req.getVocabularies().isEmpty();
        boolean hasGrammars = req.getGrammars() != null && !req.getGrammars().isEmpty();
        boolean hasConversations = req.getConversations() != null && !req.getConversations().isEmpty();
        
        if (!hasVocabularies && !hasGrammars && !hasConversations) {
            throw new RuntimeException("Vui lòng thêm ít nhất một trong: Từ vựng, Ngữ pháp, hoặc Hội thoại");
        }
        
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + id));

        lesson.setName(req.getName());
        lesson.setLessonNumber(req.getLessonNumber());
        lesson.setLevel(req.getLevel());
        if (req.getAudioUrl() != null && !req.getAudioUrl().isEmpty()) {
            lesson.setAudioUrl(req.getAudioUrl());
        }
        
        if (req.getClassroomId() != null) {
            Classroom classroom = classroomRepository.findById(req.getClassroomId())
                    .orElseThrow(() -> new RuntimeException("Classroom not found with id: " + req.getClassroomId()));
            Account currentAccount = SecurityUtils.getAuthenticatedAccount();
            // Kiểm tra quyền: chỉ giáo viên của lớp mới có thể gán bài học cho lớp đó
            if (currentAccount != null && classroom.getTeacher() != null) {
                if (!classroom.getTeacher().getId().equals(currentAccount.getId()) && 
                    !"ADMIN".equalsIgnoreCase(currentAccount.getRole())) {
                    throw new RuntimeException("You don't have permission to assign lessons to this classroom");
                }
            }
            lesson.setClassroom(classroom);
        } else {
        }

        if (req.getVocabularies() != null) {
            lesson.getVocabularies().clear();

            int vocabIndex = 0;
            for (VocabularyDTO vDto : req.getVocabularies()) {
                vocabIndex++;
                // Validate từ vựng
                if (vDto.getWordEnglish() == null || vDto.getWordEnglish().trim().isEmpty()) {
                    throw new RuntimeException("Từ vựng thứ " + vocabIndex + ": Vui lòng nhập từ tiếng Anh");
                }
                if (vDto.getVietnameseMeaning() == null || vDto.getVietnameseMeaning().trim().isEmpty()) {
                    throw new RuntimeException("Từ vựng thứ " + vocabIndex + ": Vui lòng nhập nghĩa tiếng Việt");
                }
                
                Vocabulary v = new Vocabulary();
                v.setLesson(lesson);
                v.setWordEnglish(vDto.getWordEnglish());
                v.setPhoneticSpelling(vDto.getPhoneticSpelling());
                v.setVietnameseMeaning(vDto.getVietnameseMeaning());
                v.setExampleSentenceEnglish(vDto.getExampleSentenceEnglish());
                v.setExampleSentenceVietnamese(vDto.getExampleSentenceVietnamese());
                v.setImageUrl(vDto.getImageUrl());
                v.setAudioUrl(vDto.getAudioUrl());

                lesson.getVocabularies().add(v);
            }
        }

        if (req.getGrammars() != null) {
            lesson.getGrammars().clear();

            int grammarIndex = 0;
            for (GrammarDTO gDto : req.getGrammars()) {
                grammarIndex++;
                // Validate ngữ pháp
                boolean hasEnglish = gDto.getExplanationEnglish() != null && !gDto.getExplanationEnglish().trim().isEmpty();
                boolean hasVietnamese = gDto.getExplanationVietnamese() != null && !gDto.getExplanationVietnamese().trim().isEmpty();
                if (!hasEnglish && !hasVietnamese) {
                    throw new RuntimeException("Ngữ pháp thứ " + grammarIndex + ": Vui lòng nhập giải thích bằng tiếng Anh hoặc tiếng Việt");
                }
                
                Grammar g = new Grammar();
                g.setLesson(lesson);
                g.setExplanationEnglish(gDto.getExplanationEnglish());
                g.setExplanationVietnamese(gDto.getExplanationVietnamese());

                lesson.getGrammars().add(g);
            }
        }

        if (req.getConversations() != null) {
            lesson.getConversations().clear();

            int convIndex = 0;
            for (LessonRequestDTO.ConversationRequestDTO cDto : req.getConversations()) {
                convIndex++;
                // Validate hội thoại
                if (cDto.getTitle() == null || cDto.getTitle().trim().isEmpty()) {
                    throw new RuntimeException("Hội thoại thứ " + convIndex + ": Vui lòng nhập tiêu đề");
                }
                if (cDto.getSentences() == null || cDto.getSentences().isEmpty()) {
                    throw new RuntimeException("Hội thoại thứ " + convIndex + ": Vui lòng thêm ít nhất một câu");
                }
                
                Conversation conv = new Conversation();
                conv.setLesson(lesson);
                conv.setTitle(cDto.getTitle());
                conv.setAudioUrl(cDto.getAudioUrl());

                int sentenceIndex = 0;
                for (LessonRequestDTO.SentenceRequestDTO sDto : cDto.getSentences()) {
                    sentenceIndex++;
                    // Validate câu
                    boolean hasEnglish = sDto.getTextEnglish() != null && !sDto.getTextEnglish().trim().isEmpty();
                    boolean hasVietnamese = sDto.getTextVietnamese() != null && !sDto.getTextVietnamese().trim().isEmpty();
                    if (!hasEnglish && !hasVietnamese) {
                        throw new RuntimeException("Hội thoại thứ " + convIndex + ", câu thứ " + sentenceIndex + ": Vui lòng nhập nội dung bằng tiếng Anh hoặc tiếng Việt");
                    }
                    
                    Sentence s = new Sentence();
                    s.setConversation(conv); // Gắn cha (Conversation)
                    s.setCharacterName(sDto.getCharacterName());
                    s.setTextEnglish(sDto.getTextEnglish());
                    s.setTextVietnamese(sDto.getTextVietnamese());

                    if (conv.getSentences() == null) conv.setSentences(new java.util.HashSet<>());
                    conv.getSentences().add(s);
                }

                lesson.getConversations().add(conv);
            }
        }

        return lessonRepository.save(lesson);
    }

    public void deleteLesson(Long id) {
        lessonRepository.deleteById(id);
    }

    @Transactional
    public PracticeSubmissionResponseDTO submitPractice(Long lessonId, PracticeSubmissionDTO submission) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        String username = authentication.getName();
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Question question = questionRepository.findById(submission.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + submission.getQuestionId()));
        
        // Verify lesson exists
        if (!lessonRepository.existsById(lessonId)) {
            throw new RuntimeException("Lesson not found with id: " + lessonId);
        }

        if (question.getLesson() == null || !question.getLesson().getId().equals(lessonId)) {
            throw new RuntimeException("Question does not belong to this lesson");
        }

        // Find correct answer
        AnswerOption correctAnswer = null;
        if (question.getAnswerOptions() != null) {
            correctAnswer = question.getAnswerOptions().stream()
                    .filter(AnswerOption::isCorrect)
                    .findFirst()
                    .orElse(null);
        }

        boolean isCorrect = false;
        if (submission.getSelectedOptionId() != null && correctAnswer != null) {
            isCorrect = correctAnswer.getId().equals(submission.getSelectedOptionId());
        } else if (submission.getTextAnswer() != null && correctAnswer != null) {
            // For text-based questions, compare text (case-insensitive, trimmed)
            isCorrect = submission.getTextAnswer().trim().equalsIgnoreCase(correctAnswer.getOptionText().trim());
        }

        int currentElo = account.getEloRating() != null ? account.getEloRating() : 1500;

        PracticeSubmissionResponseDTO response = new PracticeSubmissionResponseDTO();
        response.setCorrect(isCorrect);
        if (correctAnswer != null) {
            response.setCorrectAnswerId(correctAnswer.getId());
            response.setCorrectAnswerText(correctAnswer.getOptionText());
        }
        response.setExplanation(question.getExplanation());
        response.setNewElo(currentElo);
        response.setEloChange(0);

        return response;
    }

    @Transactional
    public AnswerSubmissionResponseDTO submitAnswer(Long lessonId, AnswerSubmissionDTO submission) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        String username = authentication.getName();
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        Question question = questionRepository.findById(submission.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Question not found with id: " + submission.getQuestionId()));
        
        if (!lessonRepository.existsById(lessonId)) {
            throw new RuntimeException("Lesson not found with id: " + lessonId);
        }

        if (question.getLesson() == null || !question.getLesson().getId().equals(lessonId)) {
            throw new RuntimeException("Question does not belong to this lesson");
        }

        AnswerOption correctAnswer = null;
        if (question.getAnswerOptions() != null) {
            correctAnswer = question.getAnswerOptions().stream()
                    .filter(AnswerOption::isCorrect)
                    .findFirst()
                    .orElse(null);
        }

        boolean isCorrect = false;
        if (submission.getSelectedOptionId() != null && correctAnswer != null) {
            // For multiple choice or true/false questions
            isCorrect = correctAnswer.getId().equals(submission.getSelectedOptionId());
        } else if (submission.getTextAnswer() != null && correctAnswer != null) {
            // For fill-in-blank questions, compare text (case-insensitive, trimmed)
            isCorrect = submission.getTextAnswer().trim().equalsIgnoreCase(correctAnswer.getOptionText().trim());
        }


        int currentElo = account.getEloRating() != null ? account.getEloRating() : 1500;

        AnswerSubmissionResponseDTO response = new AnswerSubmissionResponseDTO();
        response.setCorrect(isCorrect);
        response.setNewElo(currentElo);
        response.setEloChange(0);
        response.setExplanation(question.getExplanation() != null ? question.getExplanation() : "");
        if (correctAnswer != null) {
            response.setCorrectAnswer(correctAnswer.getOptionText());
        }

        return response;
    }
}