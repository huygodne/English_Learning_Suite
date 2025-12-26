package com.ptit.englishlearningsuite.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ptit.englishlearningsuite.dto.AIImportLessonDTO;
import com.ptit.englishlearningsuite.dto.AIImportTestDTO;
import com.ptit.englishlearningsuite.entity.*;
import com.ptit.englishlearningsuite.repository.LessonRepository;
import com.ptit.englishlearningsuite.repository.TestRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
public class ContentImportService {

    private static final Logger log = LoggerFactory.getLogger(ContentImportService.class);

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private TestRepository testRepository;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // --- PROMPT TEMPLATES ---

    private static final String LESSON_IMPORT_PROMPT = """
        You are an expert educational content extractor.
        Analyze the provided text (extracted from a PDF lesson) and structure it into a JSON object.
        
        INPUT TEXT:
        %s
        
        TASK:
        Extract the following fields:
        - name (Lesson title)
        - lessonNumber (Infer from text, default to 1)
        - level (Infer difficulty 1-5, default 1)
        - description (A short summary in Vietnamese)
        - vocabularies (List of words, phonetics, meanings, examples)
        - grammars (Grammar rules, explanations, structure/formula)
        - conversations (Dialogues with character names and sentences)
        
        OUTPUT FORMAT (Strict JSON, No Markdown):
        {
          "name": "string",
          "lessonNumber": int,
          "level": int,
          "description": "string",
          "vocabularies": [
            { "wordEnglish": "...", "phoneticSpelling": "...", "vietnameseMeaning": "...", "exampleSentenceEnglish": "...", "exampleSentenceVietnamese": "..." }
          ],
          "grammars": [
            { "ruleName": "...", "explanationEnglish": "...", "explanationVietnamese": "...", "structure": "..." }
          ],
          "conversations": [
            { 
              "title": "...", 
              "sentences": [ 
                { "characterName": "...", "textEnglish": "...", "textVietnamese": "..." } 
              ] 
            }
          ]
        }
        """;

    private static final String TEST_IMPORT_PROMPT = """
        You are an expert exam creator.
        Analyze the provided text (extracted from a PDF test) and structure it into a JSON object.
        
        INPUT TEXT:
        %s
        
        TASK:
        1. Extract the test name, level, and all multiple-choice questions.
        2. CRITICAL: Identify the CORRECT answer.
           - If the text contains an "Answer Key", use it.
           - If NO answer key is provided, YOU MUST SOLVE THE QUESTION yourself and mark the most logical answer as correct.
           - There must be exactly one correct answer per question (for SINGLE_CHOICE).
        
        OUTPUT FORMAT (Strict JSON, No Markdown):
        {
          "name": "string",
          "level": int,
          "questions": [
            {
              "questionText": "...",
              "questionType": "SINGLE_CHOICE",
              "answerOptions": [
                { "optionText": "...", "isCorrect": boolean }
              ]
            }
          ]
        }
        """;

    // --- PUBLIC METHODS ---

    @Transactional
    public void importLessonFromPdf(MultipartFile file) throws IOException {
        String pdfText = extractTextFromPdf(file);
        // Giới hạn ký tự để tránh lỗi Token Limit của Gemini
        if (pdfText.length() > 30000) pdfText = pdfText.substring(0, 30000);

        String jsonResponse = callGemini(String.format(LESSON_IMPORT_PROMPT, pdfText));
        AIImportLessonDTO dto = parseJson(jsonResponse, AIImportLessonDTO.class);

        saveLessonToDb(dto);
    }

    @Transactional
    public void importTestFromPdf(MultipartFile file) throws IOException {
        String pdfText = extractTextFromPdf(file);
        if (pdfText.length() > 30000) pdfText = pdfText.substring(0, 30000);

        String jsonResponse = callGemini(String.format(TEST_IMPORT_PROMPT, pdfText));
        AIImportTestDTO dto = parseJson(jsonResponse, AIImportTestDTO.class);

        saveTestToDb(dto);
    }

    // --- PRIVATE HELPER METHODS ---

    private String extractTextFromPdf(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String callGemini(String prompt) {
        String fullApiUrl = apiUrl + "?key=" + apiKey;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> textPart = new HashMap<>();
        textPart.put("text", prompt);
        Map<String, Object> content = new HashMap<>();
        content.put("parts", Collections.singletonList(textPart));
        content.put("role", "user");
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", Collections.singletonList(content));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            Map response = restTemplate.postForObject(fullApiUrl, entity, Map.class);
            return extractJsonFromResponse(response);
        } catch (Exception e) {
            log.error("Gemini API Call Failed", e);
            throw new RuntimeException("Lỗi khi gọi AI phân tích nội dung: " + e.getMessage());
        }
    }

    private String extractJsonFromResponse(Map response) {
        try {
            List candidates = (List) response.get("candidates");
            Map content = (Map) ((Map) candidates.get(0)).get("content");
            List parts = (List) content.get("parts");
            String rawText = (String) ((Map) parts.get(0)).get("text");

            return extractJsonObject(rawText);
        } catch (Exception e) {
            throw new RuntimeException("AI trả về định dạng không hợp lệ.");
        }
    }

    private String extractJsonObject(String text) {
        if (text == null) return "{}";
        String cleaned = text.trim();
        if (cleaned.startsWith("```json")) cleaned = cleaned.substring(7);
        else if (cleaned.startsWith("```")) cleaned = cleaned.substring(3);
        if (cleaned.endsWith("```")) cleaned = cleaned.substring(0, cleaned.length() - 3);

        int firstBrace = cleaned.indexOf('{');
        int lastBrace = cleaned.lastIndexOf('}');
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            return cleaned.substring(firstBrace, lastBrace + 1);
        }
        return cleaned.trim();
    }

    private <T> T parseJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            log.error("Failed to parse JSON: {}", json);
            throw new RuntimeException("Lỗi Parse JSON từ AI: " + e.getMessage());
        }
    }

    // --- SAVE LOGIC (MAPPING DTO TO ENTITY) ---

    private void saveLessonToDb(AIImportLessonDTO dto) {
        Lesson lesson = new Lesson();
        lesson.setName(dto.getName());
        lesson.setLessonNumber(dto.getLessonNumber());
        lesson.setLevel(dto.getLevel());

        // 1. Map Vocabularies
        Set<Vocabulary> vocabSet = new HashSet<>();
        if (dto.getVocabularies() != null) {
            for (AIImportLessonDTO.VocabularyItem item : dto.getVocabularies()) {
                Vocabulary v = new Vocabulary();
                v.setWordEnglish(item.getWordEnglish());
                v.setPhoneticSpelling(item.getPhoneticSpelling());
                v.setVietnameseMeaning(item.getVietnameseMeaning());
                v.setExampleSentenceEnglish(item.getExampleSentenceEnglish());
                v.setExampleSentenceVietnamese(item.getExampleSentenceVietnamese());

                v.setLesson(lesson); // Set parent references child
                vocabSet.add(v);
            }
        }
        lesson.setVocabularies(vocabSet);

        // 2. Map Grammars
        Set<Grammar> grammarSet = new HashSet<>();
        if (dto.getGrammars() != null) {
            for (AIImportLessonDTO.GrammarItem item : dto.getGrammars()) {
                Grammar g = new Grammar();
                // Map các trường tương ứng với Entity Grammar của bạn
                g.setExplanationEnglish(item.getExplanationEnglish());
                g.setExplanationVietnamese(item.getExplanationVietnamese());
                String fullExplanation = "Rule: " + item.getRuleName() + "\n" +
                        "Structure: " + item.getStructure() + "\n\n" +
                        item.getExplanationEnglish();
                g.setExplanationEnglish(fullExplanation);

                g.setLesson(lesson); // Set parent references child
                grammarSet.add(g);
            }
        }
        lesson.setGrammars(grammarSet);

        // 3. Map Conversations
        Set<Conversation> conversationSet = new HashSet<>();
        if (dto.getConversations() != null) {
            for (AIImportLessonDTO.ConversationItem item : dto.getConversations()) {
                Conversation c = new Conversation();
                c.setTitle(item.getTitle());
                c.setLesson(lesson); // Set parent references child

                // Map Sentences bên trong Conversation
                Set<Sentence> sentenceSet = new HashSet<>();
                if (item.getSentences() != null) {
                    for (AIImportLessonDTO.ConversationItem.Sentence sentenceItem : item.getSentences()) {
                        Sentence s = new Sentence();
                        s.setCharacterName(sentenceItem.getCharacterName());
                        s.setTextEnglish(sentenceItem.getTextEnglish());
                        s.setTextVietnamese(sentenceItem.getTextVietnamese());

                        s.setConversation(c); // Quan trọng: Set parent cho sentence
                        sentenceSet.add(s);
                    }
                }
                c.setSentences(sentenceSet);
                conversationSet.add(c);
            }
        }
        lesson.setConversations(conversationSet);

        // Lưu Lesson (Cascade ALL sẽ tự lưu Vocab, Grammar, Conversation, Sentence)
        lessonRepository.save(lesson);
    }

    private void saveTestToDb(AIImportTestDTO dto) {
        Test test = new Test();
        test.setName(dto.getName());
        test.setLevel(dto.getLevel());

        Set<Question> questionSet = new HashSet<>();
        if (dto.getQuestions() != null) {
            for (AIImportTestDTO.AIQuestion qDto : dto.getQuestions()) {
                Question q = new Question();
                q.setQuestionText(qDto.getQuestionText());
                q.setQuestionType("SINGLE_CHOICE"); // Mặc định là trắc nghiệm 1 đáp án
                q.setTest(test);

                Set<AnswerOption> optionSet = new HashSet<>();
                if (qDto.getAnswerOptions() != null) {
                    for (AIImportTestDTO.AIAnswer aDto : qDto.getAnswerOptions()) {
                        AnswerOption a = new AnswerOption();
                        a.setOptionText(aDto.getOptionText());

                        // Lấy giá trị true/false từ AI
                        a.setCorrect(aDto.isCorrect());

                        a.setQuestion(q);
                        optionSet.add(a);
                    }
                }
                q.setAnswerOptions(optionSet);
                questionSet.add(q);
            }
        }
        test.setQuestions(questionSet);
        testRepository.save(test);
    }
}