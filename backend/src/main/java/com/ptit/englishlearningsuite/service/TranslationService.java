package com.ptit.englishlearningsuite.service;

import com.ptit.englishlearningsuite.dto.TranslationRequestDTO;
import com.ptit.englishlearningsuite.dto.TranslationResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class TranslationService {

    @Autowired
    private RestTemplate restTemplate;

    public TranslationResponseDTO translate(TranslationRequestDTO request) {
        Instant start = Instant.now();

        try {
            String libreResult = callLibreTranslate(request);
            return new TranslationResponseDTO(libreResult, "LibreTranslate", Duration.between(start, Instant.now()).toMillis());
        } catch (Exception primaryException) {
            String fallback = callMyMemory(request);
            return new TranslationResponseDTO(fallback, "MyMemory", Duration.between(start, Instant.now()).toMillis());
        }
    }

    private String callLibreTranslate(TranslationRequestDTO request) {
        String url = "https://libretranslate.de/translate";
        Map<String, Object> payload = new HashMap<>();
        payload.put("q", request.getText());
        payload.put("source", request.getSourceLang());
        payload.put("target", request.getTargetLang());
        payload.put("format", "text");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payload, headers);

        try {
            Map<?, ?> response = restTemplate.postForObject(url, entity, Map.class);
            if (response != null && response.get("translatedText") != null) {
                return decodeText(response.get("translatedText").toString());
            }
        } catch (Exception ex) {
            throw new RuntimeException("Không thể dịch văn bản (LibreTranslate lỗi)", ex);
        }
        throw new RuntimeException("Không thể dịch văn bản (LibreTranslate không phản hồi)");
    }

    private String callMyMemory(TranslationRequestDTO request) {
        try {
            String encodedText = URLEncoder.encode(request.getText(), StandardCharsets.UTF_8);
            String url = String.format(
                    "https://api.mymemory.translated.net/get?q=%s&langpair=%s|%s",
                    encodedText,
                    request.getSourceLang(),
                    request.getTargetLang());

            Map<?, ?> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey("responseData")) {
                Object responseData = response.get("responseData");
                if (responseData instanceof Map<?, ?> data && data.get("translatedText") != null) {
                    // QUAN TRỌNG: Decode kết quả trả về để xử lý %0A, %20...
                    return decodeText(data.get("translatedText").toString());
                }
            }
        } catch (Exception e) {
            // Log lỗi nếu cần
        }
        return "Không thể dịch văn bản (Lỗi kết nối dịch vụ)";
    }

    private String decodeText(String input) {
        if (input == null) return "";
        try {
            String decoded = URLDecoder.decode(input, StandardCharsets.UTF_8);

            return decoded;
        } catch (Exception e) {
            return input; // Nếu lỗi decode thì trả về nguyên gốc
        }
    }
}