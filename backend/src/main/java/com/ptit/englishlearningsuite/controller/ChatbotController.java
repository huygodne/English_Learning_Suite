package com.ptit.englishlearningsuite.controller;

import com.ptit.englishlearningsuite.dto.ChatMessageDTO;
import com.ptit.englishlearningsuite.dto.ChatRequestDTO;
import com.ptit.englishlearningsuite.dto.ChatResponseDTO;
import com.ptit.englishlearningsuite.service.ChatbotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chatbot")
public class ChatbotController {

    @Autowired
    private ChatbotService chatbotService;

    @PostMapping("/send")
    public ResponseEntity<ChatResponseDTO> sendMessage(@RequestBody ChatRequestDTO request) {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();

            String reply = chatbotService.getReplyAndSave(request.getUserMessage(), username);

            ChatResponseDTO response = new ChatResponseDTO();
            response.setBotReply(reply);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            ChatResponseDTO errorResponse = new ChatResponseDTO();
            errorResponse.setBotReply("Xin lỗi, hiện tại hệ thống đang gặp trục trặc: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<ChatMessageDTO>> getChatHistory() {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();

            List<ChatMessageDTO> history = chatbotService.getChatHistory(username);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }
}