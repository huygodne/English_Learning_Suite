package com.ptit.englishlearningsuite.service;

import com.fasterxml.jackson.databind.JsonNode; // Import thêm
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ptit.englishlearningsuite.dto.AIImportLessonDTO;
import com.ptit.englishlearningsuite.dto.AIImportTestDTO;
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
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
public class ContentImportService {

    private static final Logger log = LoggerFactory.getLogger(ContentImportService.class);

    @Autowired
    private RestTemplate restTemplate;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url2}")
    private String apiUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // --- 1. PROMPT CHO BÀI HỌC (LESSON) ---
    private static final String LESSON_IMPORT_PROMPT = """
        You are a strict educational content extractor.
        
        INPUT TEXT:
        %s
        
        --- STEP 1: VALIDATION (CRITICAL) ---
        Check the input text for the following conditions:
        1. Is this content related to English learning? (If it's about cooking, coding, or unrelated topics -> REJECT).
        2. Is this a TEST/EXAM? (If the text contains mostly "Question 1: A. B. C. D." or "Choose the correct answer" -> REJECT).
        
        IF REJECTED, RETURN EXACTLY THIS JSON:
        { "error": "WRONG_CONTENT_TYPE", "message": "Nội dung không phù hợp hoặc bạn đang upload nhầm Đề thi vào mục Bài học." }
        
        --- STEP 2: EXTRACTION (Only if Validation passed) ---
        Extract content strictly. DO NOT summarize. Use the original text from the PDF as much as possible.
        
        Fields to extract:
        - name: The title of the lesson.
        - lessonNumber: Infer from text (e.g., "Unit 5" -> 5).
        - level: Estimate difficulty 1-5.
        - description: Summarize the topic in Vietnamese.
        - vocabularies: Extract words. If meaning/phonetic is missing, generate them.
        - grammars: 
            * ruleName: The name of the grammar point.
            * structure: The formula (e.g., S + V-ed).
            * explanationEnglish: Keep original text.
            * explanationVietnamese: Translate explanation if needed.
        - conversations: Extract dialogues exactly as written.
        
        OUTPUT FORMAT (Strict JSON):
        {
          "name": "string",
          "lessonNumber": int,
          "level": int,
          "description": "string",
          "vocabularies": [ ... ],
          "grammars": [ ... ],
          "conversations": [ ... ]
        }
        """;

    // --- 2. PROMPT CHO BÀI KIỂM TRA (TEST) ---
    private static final String TEST_IMPORT_PROMPT = """
        You are a strict exam creator.
        
        INPUT TEXT:
        %s
        
        --- STEP 1: VALIDATION (CRITICAL) ---
        Check the input text for the following conditions:
        1. Is this content related to English learning?
        2. Is this a LESSON/THEORY? (If the text is mostly vocabulary lists, grammar explanations, reading passages WITHOUT questions -> REJECT).
        
        IF REJECTED, RETURN EXACTLY THIS JSON:
        { "error": "WRONG_CONTENT_TYPE", "message": "Nội dung không phù hợp hoặc bạn đang upload nhầm Bài học lý thuyết vào mục Đề thi." }
        
        --- STEP 2: EXTRACTION ---
        Extract all multiple-choice questions.
        - CRITICAL: Identify the CORRECT answer.
        - If "Answer Key" exists, use it.
        - If NO Answer Key, YOU MUST SOLVE IT and mark `isCorrect: true` for the best answer.
        
        OUTPUT FORMAT (Strict JSON):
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

    public AIImportLessonDTO importLessonFromPdf(MultipartFile file) throws IOException {
        String pdfText = extractTextFromPdf(file);
        if (pdfText.length() > 30000) pdfText = pdfText.substring(0, 30000);

        String jsonResponse = callGemini(String.format(LESSON_IMPORT_PROMPT, pdfText));
        return parseJson(jsonResponse, AIImportLessonDTO.class);
    }

    public AIImportTestDTO importTestFromPdf(MultipartFile file) throws IOException {
        String pdfText = extractTextFromPdf(file);
        if (pdfText.length() > 30000) pdfText = pdfText.substring(0, 30000);

        String jsonResponse = callGemini(String.format(TEST_IMPORT_PROMPT, pdfText));
        return parseJson(jsonResponse, AIImportTestDTO.class);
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
            throw new RuntimeException("Lỗi kết nối AI: " + e.getMessage());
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

    // --- LOGIC PARSE MỚI: CHECK LỖI TỪ AI ---
    private <T> T parseJson(String json, Class<T> clazz) {
        try {
            // Bước 1: Đọc dưới dạng JsonNode để kiểm tra lỗi trước
            JsonNode rootNode = objectMapper.readTree(json);

            // Bước 2: Kiểm tra xem AI có trả về lỗi validation không
            if (rootNode.has("error")) {
                String message = rootNode.has("message")
                        ? rootNode.get("message").asText()
                        : "Nội dung file không hợp lệ.";
                throw new IllegalArgumentException(message); // Ném lỗi này ra Controller
            }

            // Bước 3: Nếu không lỗi, map vào DTO bình thường
            return objectMapper.treeToValue(rootNode, clazz);

        } catch (IllegalArgumentException e) {
            throw e; // Ném tiếp lỗi validation
        } catch (Exception e) {
            log.error("Failed to parse JSON: {}", json);
            throw new RuntimeException("Lỗi đọc dữ liệu từ AI. Hãy thử file PDF rõ nét hơn.");
        }
    }
}