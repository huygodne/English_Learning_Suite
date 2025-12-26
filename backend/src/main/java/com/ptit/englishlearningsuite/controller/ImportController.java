package com.ptit.englishlearningsuite.controller;

import com.ptit.englishlearningsuite.dto.AIImportLessonDTO;
import com.ptit.englishlearningsuite.dto.AIImportTestDTO;
import com.ptit.englishlearningsuite.service.ContentImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/import")
@PreAuthorize("hasRole('ADMIN')") // Bảo vệ endpoint
public class ImportController {

    @Autowired
    private ContentImportService contentImportService;

    @PostMapping("/lesson")
    public ResponseEntity<?> importLesson(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty() || !file.getContentType().equals("application/pdf")) {
            return ResponseEntity.badRequest().body("Vui lòng upload file PDF hợp lệ.");
        }
        try {
            // Service giờ trả về DTO
            AIImportLessonDTO data = contentImportService.importLessonFromPdf(file);
            // Trả DTO về cho Frontend
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Lỗi phân tích: " + e.getMessage());
        }
    }

    @PostMapping("/test")
    public ResponseEntity<?> importTest(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty() || !file.getContentType().equals("application/pdf")) {
            return ResponseEntity.badRequest().body("Vui lòng upload file PDF hợp lệ.");
        }
        try {
            AIImportTestDTO data = contentImportService.importTestFromPdf(file);
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Lỗi phân tích: " + e.getMessage());
        }
    }
}