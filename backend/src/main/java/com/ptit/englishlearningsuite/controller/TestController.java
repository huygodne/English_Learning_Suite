package com.ptit.englishlearningsuite.controller;

import com.ptit.englishlearningsuite.dto.*;
import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.Test;
import com.ptit.englishlearningsuite.repository.TestRepository;
import com.ptit.englishlearningsuite.service.TestAIService;
import com.ptit.englishlearningsuite.service.TestService;
import com.ptit.englishlearningsuite.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tests")
@CrossOrigin(origins = "*")
public class TestController {

    @Autowired
    private TestService testService;

    @Autowired
    private TestAIService testAIService;

    @Autowired
    private TestRepository testRepository;

    @GetMapping
    public ResponseEntity<?> getAllTests(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        List<TestSummaryDTO> allTests = testService.getAllTests();
        
        // Nếu không có pagination params, trả về array như cũ (backward compatible)
        if (page == null && size == null) {
            return ResponseEntity.ok(allTests);
        }
        
        // Có pagination params, trả về object với pagination info
        int pageNum = page != null ? page : 0;
        int sizeNum = size != null ? size : 10;
        int total = allTests.size();
        int start = pageNum * sizeNum;
        int end = Math.min(start + sizeNum, total);
        List<TestSummaryDTO> paginatedTests = start < total 
                ? allTests.subList(start, end)
                : new java.util.ArrayList<>();
        
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("tests", paginatedTests);
        response.put("total", total);
        response.put("page", pageNum);
        response.put("size", sizeNum);
        response.put("totalPages", (int) Math.ceil((double) total / sizeNum));
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TestDetailDTO> getTestDetails(@PathVariable Long id) {
        try {
            TestDetailDTO testDto = testService.getTestById(id);
            return ResponseEntity.ok(testDto);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitTest(@RequestBody TestSubmissionDTO submission) {
        try {
            int score = testService.submitTest(submission);
            Map<String, Integer> response = Collections.singletonMap("score", score);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Lỗi xử lý nộp bài: " + e.getMessage());
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> createTest(@RequestBody TestRequestDTO request) {
        try {
            Test test = testService.createTest(request);

            if (Boolean.TRUE.equals(request.getAnalyzeWithAI())) {
                try {
                    TestAnalysisResult analysis = testAIService.analyzeTest(test);
                    testAIService.applyAnalysisResult(test, analysis);
                } catch (Exception e) {
                    System.err.println("Phân tích AI thất bại cho bài kiểm tra " + test.getId() + ": " + e.getMessage());
                }
            }

            try {
                return ResponseEntity.ok(testService.getTestById(test.getId()));
            } catch (Exception e) {
                System.err.println("Cảnh báo: Không thể lấy thông tin chi tiết về bài kiểm tra, thay vào đó trả về bản tóm tắt: " + e.getMessage());
                TestSummaryDTO summary = testService.getAllTests().stream()
                        .filter(t -> t.getId().equals(test.getId()))
                        .findFirst()
                        .orElse(null);
                if (summary != null) {
                    return ResponseEntity.ok(summary);
                }
                return ResponseEntity.ok(Collections.singletonMap("id", test.getId()));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi tạo bài kiểm tra: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> updateTest(@PathVariable Long id, @RequestBody TestRequestDTO request) {
        Test test = testService.updateTest(id, request);

        if (Boolean.TRUE.equals(request.getAnalyzeWithAI())) {
            try {
                TestAnalysisResult analysis = testAIService.analyzeTest(test);
                testAIService.applyAnalysisResult(test, analysis);
            } catch (Exception e) {
                System.err.println("Phân tích AI thất bại cho bài kiểm tra " + test.getId() + ": " + e.getMessage());
            }
        }

        return ResponseEntity.ok(testService.getTestById(test.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> deleteTest(@PathVariable Long id) {
        try {
            Account currentAccount = SecurityUtils.getAuthenticatedAccount();
            Test test = testRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài kiểm tra"));
            
            if (!"ADMIN".equalsIgnoreCase(currentAccount.getRole())) {
                if (test.getTeacher() == null || !test.getTeacher().getId().equals(currentAccount.getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Bạn chỉ có thể xóa bài kiểm tra của chính mình");
                }
            }
            
            testService.deleteTest(id);
            return ResponseEntity.ok("Xóa bài kiểm tra có ID: " + id);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Lỗi: " + e.getMessage());
        }
    }
}