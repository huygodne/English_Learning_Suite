package com.ptit.englishlearningsuite.service;

import com.fasterxml.jackson.databind.JsonNode;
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
        
        --- INSTRUCTION ---
        Analyze the text and extract English lesson content.
        
        CRITICAL VALIDATION RULES:
        1. If the text looks like a multiple-choice EXAM (contains "Question 1", "Choose A, B, C"), return: { "validationError": "FILE_TYPE_MISMATCH", "message": "Có vẻ bạn đang upload ĐỀ THI vào mục BÀI HỌC." }
        2. If the text is NOT related to English learning (e.g., Cooking recipe, Math), return: { "validationError": "INVALID_CONTENT", "message": "Nội dung không liên quan đến tiếng Anh." }
        
        If valid, EXTRACT JSON:
        {
          "name": "Extract Lesson Title",
          "lessonNumber": 1, 
          "level": 1,
          "description": "Summarize in Vietnamese",
          "vocabularies": [
             { "wordEnglish": "...", "vietnameseMeaning": "...", "partOfSpeech": "noun/verb...", "phoneticSpelling": "/.../" }
          ],
          "grammars": [
             { "ruleName": "...", "structure": "...", "explanationEnglish": "...", "explanationVietnamese": "..." }
          ],
          "conversations": [
             { "title": "...", "sentences": [ { "characterName": "A", "textEnglish": "...", "textVietnamese": "..." } ] }
          ]
        }
        
        IMPORTANT: 
        - If you find vocabulary but no grammar, leave "grammars": []. 
        - Do not hallucinate. Only extract what is in the text.
        """;

    // --- 2. PROMPT CHO BÀI KIỂM TRA (TEST) ---
    private static final String TEST_IMPORT_PROMPT = """
        You are a strict exam creator.
        
        INPUT TEXT:
        %s
        
        --- INSTRUCTION ---
        Extract multiple-choice questions from the text.
        
        CRITICAL VALIDATION RULES:
        1. If the text looks like a THEORY LESSON (vocab list, grammar rule, NO questions), return: { "validationError": "FILE_TYPE_MISMATCH", "message": "Có vẻ bạn đang upload BÀI HỌC LÝ THUYẾT vào mục ĐỀ THI." }
        
        If valid, EXTRACT JSON:
        {
          "name": "Extract Test Title",
          "level": 1,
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
        
        IMPORTANT:
        - You MUST identify the correct answer. If not marked in text, SOLVE IT yourself.
        """;

    // --- PUBLIC METHODS ---

    public AIImportLessonDTO importLessonFromPdf(MultipartFile file) throws IOException {
        String pdfText = extractTextFromPdf(file);
        // Giới hạn ký tự để tránh lỗi Quota của Gemini (khoảng 10-15 trang PDF)
        if (pdfText.length() > 30000) pdfText = pdfText.substring(0, 30000);

        // Nếu file quá ngắn (PDF trắng hoặc ảnh)
        if (pdfText.trim().length() < 50) {
            throw new IllegalArgumentException("File PDF không có nội dung văn bản (có thể là file scan ảnh). Vui lòng dùng file PDF văn bản.");
        }

        String jsonResponse = callGemini(String.format(LESSON_IMPORT_PROMPT, pdfText));
        return parseJson(jsonResponse, AIImportLessonDTO.class);
    }

    public AIImportTestDTO importTestFromPdf(MultipartFile file) throws IOException {
        String pdfText = extractTextFromPdf(file);
        if (pdfText.length() > 30000) pdfText = pdfText.substring(0, 30000);

        if (pdfText.trim().length() < 50) {
            throw new IllegalArgumentException("File PDF không có nội dung văn bản.");
        }

        String jsonResponse = callGemini(String.format(TEST_IMPORT_PROMPT, pdfText));
        return parseJson(jsonResponse, AIImportTestDTO.class);
    }

    // --- PRIVATE HELPER METHODS ---

    private String extractTextFromPdf(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            if (document.isEncrypted()) {
                throw new IOException("File PDF bị mã hóa (có mật khẩu). Vui lòng gỡ mật khẩu.");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException e) {
            log.error("Error reading PDF", e);
            throw new IOException("Lỗi đọc file PDF: " + e.getMessage());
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
        // Thêm config để ép AI trả về JSON chuẩn hơn
        Map<String, Object> generationConfig = new HashMap<>();
        generationConfig.put("temperature", 0.2); // Giảm sáng tạo để tăng độ chính xác
        requestBody.put("generationConfig", generationConfig);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            Map response = restTemplate.postForObject(fullApiUrl, entity, Map.class);
            return extractJsonFromResponse(response);
        } catch (Exception e) {
            log.error("Gemini API Call Failed", e);
            throw new RuntimeException("Không thể kết nối tới AI Server. Vui lòng thử lại sau.");
        }
    }

    private String extractJsonFromResponse(Map response) {
        try {
            List candidates = (List) response.get("candidates");
            if (candidates == null || candidates.isEmpty()) return "{}";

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
        // Xử lý Markdown code block
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }

        int firstBrace = cleaned.indexOf('{');
        int lastBrace = cleaned.lastIndexOf('}');
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            return cleaned.substring(firstBrace, lastBrace + 1);
        }
        return cleaned.trim();
    }

    // --- LOGIC PARSE & VALIDATION ---
    private <T> T parseJson(String json, Class<T> clazz) {
        try {
            JsonNode rootNode = objectMapper.readTree(json);

            // 1. Check lỗi Logic từ AI (File Type Mismatch)
            if (rootNode.has("validationError")) {
                String msg = rootNode.has("message") ? rootNode.get("message").asText() : "Nội dung không hợp lệ";
                throw new IllegalArgumentException(msg); // Ném ra để Controller bắt
            }

            // 2. Map vào DTO
            T result = objectMapper.treeToValue(rootNode, clazz);

            // 3. Check xem DTO có dữ liệu thực không (Tránh trường hợp trả về object rỗng)
            if (result instanceof AIImportLessonDTO) {
                AIImportLessonDTO dto = (AIImportLessonDTO) result;
                boolean hasVocab = dto.getVocabularies() != null && !dto.getVocabularies().isEmpty();
                boolean hasGrammar = dto.getGrammars() != null && !dto.getGrammars().isEmpty();
                boolean hasConv = dto.getConversations() != null && !dto.getConversations().isEmpty();

                if (!hasVocab && !hasGrammar && !hasConv) {
                    throw new IllegalArgumentException("AI không tìm thấy nội dung bài học nào trong file này. Hãy kiểm tra lại file PDF.");
                }
            } else if (result instanceof AIImportTestDTO) {
                AIImportTestDTO dto = (AIImportTestDTO) result;
                if (dto.getQuestions() == null || dto.getQuestions().isEmpty()) {
                    throw new IllegalArgumentException("AI không tìm thấy câu hỏi trắc nghiệm nào. Hãy đảm bảo file có định dạng câu hỏi rõ ràng.");
                }
            }

            return result;

        } catch (IllegalArgumentException e) {
            throw e; // Lỗi validation thì ném tiếp
        } catch (Exception e) {
            log.error("Failed to parse JSON: {}", json);
            // Fallback: Đôi khi AI trả về JSON lỗi nhẹ, thử clean lại
            throw new RuntimeException("Cấu trúc file PDF quá phức tạp hoặc AI không đọc được. Vui lòng thử file đơn giản hơn.");
        }
    }
}