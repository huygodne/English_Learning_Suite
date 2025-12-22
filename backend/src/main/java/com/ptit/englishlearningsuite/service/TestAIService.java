package com.ptit.englishlearningsuite.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ptit.englishlearningsuite.dto.TestAnalysisResult;
import com.ptit.englishlearningsuite.entity.Test;
import com.ptit.englishlearningsuite.repository.TestRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Service phân tích độ khó bài kiểm tra bằng AI (Gemini) + rule-based fallback.
 */
@Service
public class TestAIService {

    private static final Logger log = LoggerFactory.getLogger(TestAIService.class);

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private TestRepository testRepository;

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.api.url:}")
    private String apiUrl;

    @Value("${test.ai.analysis.enabled:true}")
    private boolean aiAnalysisEnabled;

    @Value("${test.ai.analysis.fallback.enabled:true}")
    private boolean fallbackEnabled;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String ANALYSIS_PROMPT_TEMPLATE = """
        You are an expert in English testing and assessment.
        
        YOUR TASK:
        Analyze the test below and OUTPUT A SINGLE VALID JSON OBJECT ONLY.
        - NO explanation.
        - NO preamble.
        - NO markdown.
        
        The JSON object MUST have exactly this field:
        {
          "difficulty_rating": <integer between 1000 and 2500>
        }
        
        Guidelines:
        - Base difficulty on test level and number of questions.
        - More questions and higher level → higher difficulty_rating.
        
        TEST METADATA:
        - Name: %s
        - Level: %d
        - Questions: %d
        
        Remember: OUTPUT ONLY THE JSON OBJECT. NOTHING ELSE.
        """;

    @PostConstruct
    private void logConfiguration() {
        if (!aiAnalysisEnabled) {
            log.info("TestAIService: AI analysis is DISABLED (test.ai.analysis.enabled=false), using rule-based only.");
        }
        if (apiKey == null || apiKey.trim().isEmpty() || "YOUR_API_KEY_HERE".equals(apiKey)) {
            log.warn("TestAIService: GEMINI_API_KEY is NOT configured or placeholder. AI calls will fail and fallback to rules.");
        }
        if (apiUrl == null || apiUrl.trim().isEmpty()) {
            log.warn("TestAIService: gemini.api.url is empty. AI calls cannot be made.");
        }
    }

    @Async
    public CompletableFuture<TestAnalysisResult> analyzeTestAsync(Test test) {
        return CompletableFuture.supplyAsync(() -> analyzeTest(test));
    }

    public TestAnalysisResult analyzeTest(Test test) {
        if (!aiAnalysisEnabled) {
            log.info("Test AI disabled, using rule-based analysis for test {}", test.getId());
            return analyzeWithRules(test);
        }

        RuntimeException lastError = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                TestAnalysisResult result = analyzeWithGemini(test);
                log.info("Gemini test analysis succeeded for test {} on attempt {}/3", test.getId(), attempt);
                return result;
            } catch (RuntimeException e) {
                lastError = e;
                log.warn("Gemini test analysis attempt {}/3 failed for test {}: {}", attempt, test.getId(), e.getMessage());
            }
        }

        log.warn("All Gemini test analysis attempts failed for test {}, using rule-based fallback", test.getId(), lastError);
        if (fallbackEnabled) {
            return analyzeWithRules(test);
        }
        throw new RuntimeException("Test AI analysis failed and fallback is disabled", lastError);
    }

    private TestAnalysisResult analyzeWithGemini(Test test) {
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.equals("YOUR_API_KEY_HERE")) {
            throw new RuntimeException("Gemini API key not configured");
        }

        String prompt = buildPrompt(test);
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
                        String json = extractJsonObject(rawText);
                        return parseAndValidate(json);
                    }
                }
            }
            throw new RuntimeException("Invalid response format from Gemini API");
        } catch (Exception e) {
            log.error("Error calling Gemini API for test {}", test.getId(), e);
            throw new RuntimeException("Failed to analyze test with Gemini API", e);
        }
    }

    private TestAnalysisResult parseAndValidate(String jsonText) {
        try {
            String cleaned = extractJsonObject(jsonText);
            TestAnalysisResult result = objectMapper.readValue(cleaned, TestAnalysisResult.class);

            if (result.getDifficultyRating() == null ||
                    result.getDifficultyRating() < 1000 ||
                    result.getDifficultyRating() > 2500) {
                throw new IllegalArgumentException("difficulty_rating must be between 1000 and 2500");
            }

            return result;
        } catch (Exception e) {
            log.error("Failed to parse test AI JSON response: {}", jsonText, e);
            throw new RuntimeException("Failed to parse test AI response", e);
        }
    }

    /**
     * Simple rule-based difficulty for test: dựa trên level và số câu hỏi.
     */
    public TestAnalysisResult analyzeWithRules(Test test) {
        TestAnalysisResult result = new TestAnalysisResult();
        int level = test.getLevel();
        int questionCount = test.getQuestions() != null ? test.getQuestions().size() : 0;

        int base = 1200 + (level - 1) * 200;
        int variation = questionCount * 10;
        int difficulty = Math.min(2500, base + variation);

        result.setDifficultyRating(difficulty);
        return result;
    }

    private String buildPrompt(Test test) {
        int questionCount = test.getQuestions() != null ? test.getQuestions().size() : 0;
        return String.format(ANALYSIS_PROMPT_TEMPLATE,
                test.getName(),
                test.getLevel(),
                questionCount
        );
    }

    public void applyAnalysisResult(Test test, TestAnalysisResult result) {
        test.setDifficultyRating(result.getDifficultyRating());
        testRepository.save(test);
    }

    private String extractJsonObject(String text) {
        if (text == null) {
            return "{}";
        }
        String cleaned = text.trim();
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

        int firstBrace = cleaned.indexOf('{');
        int lastBrace = cleaned.lastIndexOf('}');
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            cleaned = cleaned.substring(firstBrace, lastBrace + 1);
        }
        return cleaned.trim();
    }
}


