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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import jakarta.annotation.PostConstruct;

import java.util.*;
import java.util.concurrent.CompletableFuture;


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
    
    @Async
    public CompletableFuture<LessonAnalysisResult> analyzeLessonAsync(Lesson lesson) {
        return CompletableFuture.supplyAsync(() -> analyzeLesson(lesson));
    }
    
    @Cacheable(value = "lessonAnalysis", key = "#lesson.id")
    public LessonAnalysisResult analyzeLesson(Lesson lesson) {
        if (!aiAnalysisEnabled) {
            log.info("AI analysis disabled, using rule-based analysis for lesson {}", lesson.getId());
            return analyzeWithRules(lesson);
        }
        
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
    
    private LessonAnalysisResult analyzeWithGemini(Lesson lesson) {
        System.out.println("LessonAIService.analyzeWithGemini - Starting analysis for lesson ID: " + lesson.getId());
        
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.equals("YOUR_API_KEY_HERE")) {
            System.err.println("LessonAIService.analyzeWithGemini - ERROR: Gemini API key not configured");
            throw new RuntimeException("Gemini API key not configured");
        }
        
        if (apiUrl == null || apiUrl.trim().isEmpty()) {
            System.err.println("LessonAIService.analyzeWithGemini - ERROR: Gemini API URL not configured");
            throw new RuntimeException("Gemini API URL not configured");
        }
        
        String prompt = buildPrompt(lesson);
        String fullApiUrl = apiUrl + "?key=" + apiKey;
        
        System.out.println("LessonAIService.analyzeWithGemini - API URL: " + apiUrl);
        System.out.println("LessonAIService.analyzeWithGemini - Prompt length: " + prompt.length() + " characters");
        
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
            System.out.println("LessonAIService.analyzeWithGemini - Sending request to Gemini API...");
            Map<String, Object> response = restTemplate.postForObject(fullApiUrl, entity, Map.class);
            
            if (response == null) {
                System.err.println("LessonAIService.analyzeWithGemini - ERROR: Response is null");
                throw new RuntimeException("Gemini API returned null response");
            }
            
            System.out.println("LessonAIService.analyzeWithGemini - Response received, keys: " + response.keySet());
            
            if (response.containsKey("error")) {
                System.err.println("LessonAIService.analyzeWithGemini - ERROR: " + response.get("error"));
                throw new RuntimeException("Gemini API error: " + response.get("error"));
            }
            
            if (response.containsKey("candidates")) {
                List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
                System.out.println("LessonAIService.analyzeWithGemini - Found " + candidates.size() + " candidates");
                
                if (!candidates.isEmpty()) {
                    Map<String, Object> contentResponse = (Map<String, Object>) candidates.get(0).get("content");
                    if (contentResponse == null) {
                        System.err.println("LessonAIService.analyzeWithGemini - ERROR: Content is null in candidate");
                        throw new RuntimeException("Invalid response format: content is null");
                    }
                    
                    List<Map<String, Object>> parts = (List<Map<String, Object>>) contentResponse.get("parts");
                    if (parts == null || parts.isEmpty()) {
                        System.err.println("LessonAIService.analyzeWithGemini - ERROR: Parts is null or empty");
                        throw new RuntimeException("Invalid response format: parts is null or empty");
                    }
                    
                    String rawText = (String) parts.get(0).get("text");
                    System.out.println("LessonAIService.analyzeWithGemini - Raw text received: " + (rawText != null ? rawText.substring(0, Math.min(200, rawText.length())) + "..." : "null"));
                    
                    String jsonText = extractJsonObject(rawText);
                    System.out.println("LessonAIService.analyzeWithGemini - Extracted JSON: " + jsonText);
                    
                    LessonAnalysisResult result = parseAndValidate(jsonText);
                    System.out.println("LessonAIService.analyzeWithGemini - Analysis result: difficulty=" + 
                        result.getDifficultyRating() + ", grammar=" + result.getGrammarWeight() + 
                        ", vocab=" + result.getVocabWeight() + ", listening=" + result.getListeningWeight());
                    return result;
                }
            }
            
            System.err.println("LessonAIService.analyzeWithGemini - ERROR: Invalid response format, no candidates found");
            throw new RuntimeException("Invalid response format from Gemini API");
        } catch (Exception e) {
            System.err.println("LessonAIService.analyzeWithGemini - EXCEPTION: " + e.getMessage());
            e.printStackTrace();
            log.error("Error calling Gemini API", e);
            throw new RuntimeException("Failed to analyze lesson with Gemini API", e);
        }
    }
    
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
    
    public LessonAnalysisResult analyzeWithRules(Lesson lesson) {
        LessonAnalysisResult result = new LessonAnalysisResult();
        
        int baseDifficulty = 1100 + (lesson.getLevel() - 1) * 200;
        int difficultyVariation = lesson.getLessonNumber() * 20;
        result.setDifficultyRating(Math.min(2500, baseDifficulty + difficultyVariation));
        
        // Tính trọng số dựa trên nội dung thực tế thay vì chỉ số lượng
        // Điều này giúp tạo ra trọng số đa dạng hơn cho các bài học
        
        // 1. Grammar weight: Dựa trên tổng độ dài của explanations
        double grammarScore = 0.0;
        if (lesson.getGrammars() != null) {
            for (var grammar : lesson.getGrammars()) {
                int explanationLength = 0;
                if (grammar.getExplanationEnglish() != null) {
                    explanationLength += grammar.getExplanationEnglish().length();
                }
                if (grammar.getExplanationVietnamese() != null) {
                    explanationLength += grammar.getExplanationVietnamese().length();
                }
                // Mỗi grammar point có base score 100 + độ dài explanation
                grammarScore += 100.0 + explanationLength * 0.1;
            }
        }
        
        // 2. Vocab weight: Dựa trên số lượng và độ dài example sentences
        double vocabScore = 0.0;
        if (lesson.getVocabularies() != null) {
            for (var vocab : lesson.getVocabularies()) {
                int exampleLength = 0;
                if (vocab.getExampleSentenceEnglish() != null) {
                    exampleLength += vocab.getExampleSentenceEnglish().length();
                }
                if (vocab.getExampleSentenceVietnamese() != null) {
                    exampleLength += vocab.getExampleSentenceVietnamese().length();
                }
                // Mỗi vocabulary có base score 50 + độ dài example
                vocabScore += 50.0 + exampleLength * 0.15;
                // Thêm điểm cho word length (từ dài hơn = phức tạp hơn)
                if (vocab.getWordEnglish() != null) {
                    vocabScore += vocab.getWordEnglish().length() * 2.0;
                }
            }
        }
        
        // 3. Listening weight: Dựa trên số conversations, số câu, và độ dài text
        double listeningScore = 0.0;
        if (lesson.getConversations() != null) {
            for (var conversation : lesson.getConversations()) {
                // Base score cho mỗi conversation
                listeningScore += 150.0;
                
                // Thêm điểm cho số câu và độ dài text
                if (conversation.getSentences() != null) {
                    for (var sentence : conversation.getSentences()) {
                        int sentenceLength = 0;
                        if (sentence.getTextEnglish() != null) {
                            sentenceLength += sentence.getTextEnglish().length();
                        }
                        if (sentence.getTextVietnamese() != null) {
                            sentenceLength += sentence.getTextVietnamese().length();
                        }
                        // Mỗi câu có base score 30 + độ dài
                        listeningScore += 30.0 + sentenceLength * 0.2;
                    }
                }
                
                // Thêm điểm nếu có audio
                if (conversation.getAudioUrl() != null && !conversation.getAudioUrl().trim().isEmpty()) {
                    listeningScore += 50.0;
                }
            }
        }
        
        // Thêm practice questions vào listening score
        if (lesson.getPracticeQuestions() != null) {
            listeningScore += lesson.getPracticeQuestions().size() * 40.0;
        }
        
        // Tính tổng score
        double totalScore = grammarScore + vocabScore + listeningScore;
        
        if (totalScore == 0) {
            // Nếu không có nội dung, dùng giá trị mặc định
            result.setGrammarWeight(0.33);
            result.setVocabWeight(0.33);
            result.setListeningWeight(0.34);
        } else {
            // Tính trọng số dựa trên tỷ lệ score
            result.setGrammarWeight(grammarScore / totalScore);
            result.setVocabWeight(vocabScore / totalScore);
            result.setListeningWeight(listeningScore / totalScore);
            result.normalize(); // Đảm bảo tổng = 1.0
        }
        
        System.out.println("LessonAIService.analyzeWithRules - Lesson ID: " + lesson.getId() + 
            ", GrammarScore: " + grammarScore + 
            ", VocabScore: " + vocabScore + 
            ", ListeningScore: " + listeningScore +
            ", Weights: grammar=" + result.getGrammarWeight() + 
            ", vocab=" + result.getVocabWeight() + 
            ", listening=" + result.getListeningWeight());
        
        return result;
    }
    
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
    
    @Transactional
    public void applyAnalysisResult(Lesson lesson, LessonAnalysisResult result) {
        // Reload lesson to ensure it's a managed entity
        Lesson managedLesson = lessonRepository.findById(lesson.getId())
                .orElseThrow(() -> new RuntimeException("Lesson not found with id: " + lesson.getId()));
        
        managedLesson.setDifficultyRating(result.getDifficultyRating());
        managedLesson.setGrammarWeight(result.getGrammarWeight());
        managedLesson.setVocabWeight(result.getVocabWeight());
        managedLesson.setListeningWeight(result.getListeningWeight());
        lessonRepository.save(managedLesson);
        
        log.info("Applied AI analysis to lesson {}: difficulty={}, grammar={}, vocab={}, listening={}", 
                managedLesson.getId(), 
                result.getDifficultyRating(),
                result.getGrammarWeight(),
                result.getVocabWeight(),
                result.getListeningWeight());
    }
    
    private static class ValidationException extends RuntimeException {
        public ValidationException(String message) {
            super(message);
        }
    }
}

