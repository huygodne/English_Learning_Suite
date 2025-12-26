package com.ptit.englishlearningsuite.controller;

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
            contentImportService.importLessonFromPdf(file);
            return ResponseEntity.ok("Import bài học thành công! AI đã trích xuất dữ liệu.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Lỗi import: " + e.getMessage());
        }
    }

    @PostMapping("/test")
    public ResponseEntity<?> importTest(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty() || !file.getContentType().equals("application/pdf")) {
            return ResponseEntity.badRequest().body("Vui lòng upload file PDF hợp lệ.");
        }
        try {
            contentImportService.importTestFromPdf(file);
            return ResponseEntity.ok("Import bài kiểm tra thành công! AI đã trích xuất câu hỏi.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Lỗi import: " + e.getMessage());
        }
    }
}