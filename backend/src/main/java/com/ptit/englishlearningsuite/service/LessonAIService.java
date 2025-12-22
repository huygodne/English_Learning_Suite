package com.ptit.englishlearningsuite.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ptit.englishlearningsuite.dto.LessonAnalysisResult;
import com.ptit.englishlearningsuite.entity.Lesson;
import com.ptit.englishlearningsuite.repository.LessonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import jakarta.annotation.PostConstruct;

import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Service để phân tích bài học bằng AI (Gemini)
 * Tự động gán difficulty_rating và weights cho bài học
 */
@Service
public class LessonAIService {
    
    private static final Logger log = LoggerFactory.getLogger(LessonAIService.class);
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private LessonRepository lessonRepository;
    
    @Value("${gemini.api.key:}")
    private String apiKey;
    
    @Value("${gemini.api.url:}")
    private String apiUrl;
    
    @Value("${lesson.ai.analysis.enabled:true}")
    private boolean aiAnalysisEnabled;
    
    @Value("${lesson.ai.analysis.fallback.enabled:true}")
    private boolean fallbackEnabled;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Prompt CHẶT CHẼ: bắt buộc chỉ trả về JSON, không markdown, không giải thích.
     */
    private static final String ANALYSIS_PROMPT_TEMPLATE = """
        You are an expert English lesson analyzer.
        
        YOUR TASK:
        Analyze the lesson below and OUTPUT A SINGLE VALID JSON OBJECT ONLY.
        - NO explanation.
        - NO preamble.
        - NO markdown.
        - DO NOT wrap the JSON in ``` or any other formatting.
        
        The JSON object MUST have exactly these fields:
        {
          "difficulty_rating": <integer between 1000 and 2500>,
          "grammar_weight": <float between 0.0 and 1.0>,
          "vocab_weight": <float between 0.0 and 1.0>,
          "listening_weight": <float between 0.0 and 1.0>
        }
        
        RULES:
        1. grammar_weight + vocab_weight + listening_weight MUST be exactly 1.0 (after rounding to 2 decimals).
        2. difficulty_rating MUST be between 1000 and 2500.
        3. Output MUST be a single JSON object on its own. Example of VALID output:
           {"difficulty_rating": 1450, "grammar_weight": 0.40, "vocab_weight": 0.35, "listening_weight": 0.25}
        
        Guidelines:
        - difficulty_rating: Based on grammar complexity, number of new vocabulary items, and dialogue length.
          + Level 1 (basic):    1100-1300
          + Level 2 (medium):   1300-1500
          + Level 3 (advanced): 1500-1700
          + Level 4 (expert):   1700-2000
          + Level 5 (master):   2000-2500
        - weights:
          + If lesson focuses on grammar → grammar_weight higher.
          + If many new words → vocab_weight higher.
          + If long dialogues / audio → listening_weight higher.
        
        LESSON METADATA:
        - Name: %s
        - Level: %d
        - Vocabulary items: %d
        - Grammar points: %d
        - Conversations: %d
        - Practice questions: %d
        
        Remember: OUTPUT ONLY THE JSON OBJECT. NOTHING ELSE.
        """;

    @PostConstruct
    private void logConfiguration() {
        if (!aiAnalysisEnabled) {
            log.info("LessonAIService: AI analysis is DISABLED (lesson.ai.analysis.enabled=false), using rule-based only.");
        }
        if (apiKey == null || apiKey.trim().isEmpty() || "YOUR_API_KEY_HERE".equals(apiKey)) {
            log.warn("LessonAIService: GEMINI_API_KEY is NOT configured or uses placeholder. AI calls will fail and fallback to rules.");
        }
        if (apiUrl == null || apiUrl.trim().isEmpty()) {
            log.warn("LessonAIService: gemini.api.url is empty. AI calls cannot be made.");
        }
    }
    
    /**
     * Phân tích bài học bằng AI (async)
     */
    @Async
    public CompletableFuture<LessonAnalysisResult> analyzeLessonAsync(Lesson lesson) {
        return CompletableFuture.supplyAsync(() -> analyzeLesson(lesson));
    }
    
    /**
     * Phân tích bài học bằng AI hoặc rule-based fallback
     */
    @Cacheable(value = "lessonAnalysis", key = "#lesson.id")
    public LessonAnalysisResult analyzeLesson(Lesson lesson) {
        if (!aiAnalysisEnabled) {
            log.info("AI analysis disabled, using rule-based analysis for lesson {}", lesson.getId());
            return analyzeWithRules(lesson);
        }
        
        // Simple retry mechanism: thử tối đa 3 lần trước khi fallback
        RuntimeException lastError = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                LessonAnalysisResult result = analyzeWithGemini(lesson);
                log.info("Gemini analysis succeeded for lesson {} on attempt {}/3", lesson.getId(), attempt);
                return result;
            } catch (RuntimeException e) {
                lastError = e;
                log.warn("Gemini analysis attempt {}/3 failed for lesson {}: {}", attempt, lesson.getId(), e.getMessage());
            }
        }
        
        log.warn("All Gemini attempts failed for lesson {}, using rule-based fallback", lesson.getId(), lastError);
        if (fallbackEnabled) {
            return analyzeWithRules(lesson);
        }
        throw new RuntimeException("AI analysis failed and fallback is disabled", lastError);
    }
    
    /**
     * Phân tích bài học bằng Gemini API
     */
    private LessonAnalysisResult analyzeWithGemini(Lesson lesson) {
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.equals("YOUR_API_KEY_HERE")) {
            throw new RuntimeException("Gemini API key not configured");
        }
        
        String prompt = buildPrompt(lesson);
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
            Map<String, Object> response = restTemplate.postForObject(fullApiUrl, entity, Map.class);
            
            if (response != null && response.containsKey("error")) {
                throw new RuntimeException("Gemini API error: " + response.get("error"));
            }
            
            if (response != null && response.containsKey("candidates")) {
                List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
                if (!candidates.isEmpty()) {
                    Map<String, Object> contentResponse = (Map<String, Object>) candidates.get(0).get("content");
                    List<Map<String, Object>> parts = (List<Map<String, Object>>) contentResponse.get("parts");
                    if (!parts.isEmpty()) {
                        String rawText = (String) parts.get(0).get("text");
                        String jsonText = extractJsonObject(rawText);
                        return parseAndValidate(jsonText);
                    }
                }
            }
            throw new RuntimeException("Invalid response format from Gemini API");
        } catch (Exception e) {
            log.error("Error calling Gemini API", e);
            throw new RuntimeException("Failed to analyze lesson with Gemini API", e);
        }
    }
    
    /**
     * Parse và validate JSON response từ Gemini
     */
    private LessonAnalysisResult parseAndValidate(String jsonText) {
        try {
            jsonText = extractJsonObject(jsonText);
            LessonAnalysisResult result = objectMapper.readValue(jsonText, LessonAnalysisResult.class);
            
            // Validate
            if (result.getDifficultyRating() == null || 
                result.getDifficultyRating() < 1000 || 
                result.getDifficultyRating() > 2500) {
                throw new ValidationException("difficulty_rating must be between 1000 and 2500");
            }
            
            if (!result.isValid()) {
                log.warn("Weights do not sum to 1.0, normalizing...");
                result.normalize();
            }
            
            return result;
        } catch (Exception e) {
            log.error("Failed to parse JSON response: {}", jsonText, e);
            throw new RuntimeException("Failed to parse AI response", e);
        }
    }

    /**
     * Lọc bỏ markdown / text thừa và cố gắng lấy ra JSON object đầu tiên.
     */
    private String extractJsonObject(String text) {
        if (text == null) {
            return "{}";
        }
        String cleaned = text.trim();

        // Bỏ các code fences kiểu ```json ... ``` nếu có
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        }
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        cleaned = cleaned.trim();

        // Tìm đoạn từ { ... } ngoài cùng đầu tiên
        int firstBrace = cleaned.indexOf('{');
        int lastBrace = cleaned.lastIndexOf('}');
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            cleaned = cleaned.substring(firstBrace, lastBrace + 1);
        }

        return cleaned.trim();
    }
    
    /**
     * Phân tích bài học bằng rule-based (fallback)
     */
    /**
     * Rule-based analysis (fallback khi AI lỗi hoặc không muốn dùng AI).
     */
    public LessonAnalysisResult analyzeWithRules(Lesson lesson) {
        LessonAnalysisResult result = new LessonAnalysisResult();
        
        // Tính difficulty_rating dựa trên level
        int baseDifficulty = 1100 + (lesson.getLevel() - 1) * 200;
        int difficultyVariation = lesson.getLessonNumber() * 20;
        result.setDifficultyRating(Math.min(2500, baseDifficulty + difficultyVariation));
        
        // Tính weights dựa trên số lượng nội dung
        int vocabCount = lesson.getVocabularies() != null ? lesson.getVocabularies().size() : 0;
        int grammarCount = lesson.getGrammars() != null ? lesson.getGrammars().size() : 0;
        int conversationCount = lesson.getConversations() != null ? lesson.getConversations().size() : 0;
        int questionCount = lesson.getPracticeQuestions() != null ? lesson.getPracticeQuestions().size() : 0;
        
        int totalContent = vocabCount + grammarCount + conversationCount + questionCount;
        if (totalContent == 0) {
            // Default weights
            result.setGrammarWeight(0.33);
            result.setVocabWeight(0.33);
            result.setListeningWeight(0.34);
        } else {
            // Tính weights dựa trên tỷ lệ
            result.setGrammarWeight((double) grammarCount / totalContent);
            result.setVocabWeight((double) vocabCount / totalContent);
            result.setListeningWeight((double) (conversationCount + questionCount) / totalContent);
            result.normalize(); // Đảm bảo tổng = 1.0
        }
        
        return result;
    }
    
    /**
     * Xây dựng prompt cho Gemini
     */
    private String buildPrompt(Lesson lesson) {
        int vocabCount = lesson.getVocabularies() != null ? lesson.getVocabularies().size() : 0;
        int grammarCount = lesson.getGrammars() != null ? lesson.getGrammars().size() : 0;
        int conversationCount = lesson.getConversations() != null ? lesson.getConversations().size() : 0;
        int questionCount = lesson.getPracticeQuestions() != null ? lesson.getPracticeQuestions().size() : 0;
        
        return String.format(ANALYSIS_PROMPT_TEMPLATE,
            lesson.getName(),
            lesson.getLevel(),
            vocabCount,
            grammarCount,
            conversationCount,
            questionCount
        );
    }
    
    /**
     * Áp dụng kết quả phân tích vào Lesson entity
     */
    public void applyAnalysisResult(Lesson lesson, LessonAnalysisResult result) {
        lesson.setDifficultyRating(result.getDifficultyRating());
        lesson.setGrammarWeight(result.getGrammarWeight());
        lesson.setVocabWeight(result.getVocabWeight());
        lesson.setListeningWeight(result.getListeningWeight());
        lessonRepository.save(lesson);
    }
    
    /**
     * Custom exception cho validation
     */
    private static class ValidationException extends RuntimeException {
        public ValidationException(String message) {
            super(message);
        }
    }
}

