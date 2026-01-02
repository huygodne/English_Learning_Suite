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
    public List<TestSummaryDTO> getAllTests() {
        return testService.getAllTests();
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
            // Trả về một đối tượng JSON chứa điểm số
            Map<String, Integer> response = Collections.singletonMap("score", score);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error processing submission: " + e.getMessage());
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ResponseEntity<?> createTest(@RequestBody TestRequestDTO request) {
        try {
            Test test = testService.createTest(request);

            if (Boolean.TRUE.equals(request.getAnalyzeWithAI())) {
                try {
                    TestAnalysisResult analysis = testAIService.analyzeTest(test);
                    testAIService.applyAnalysisResult(test, analysis);
                } catch (Exception e) {
                    // Không làm fail request, chỉ log lỗi
                    System.err.println("Test AI analysis failed for test " + test.getId() + ": " + e.getMessage());
                }
            }

            // Trả về test detail, nếu có lỗi thì trả về summary thay vì fail
            try {
                return ResponseEntity.ok(testService.getTestById(test.getId()));
            } catch (Exception e) {
                // Nếu không lấy được detail (có thể do quyền), trả về summary
                System.err.println("Warning: Could not get test details, returning summary instead: " + e.getMessage());
                TestSummaryDTO summary = testService.getAllTests().stream()
                        .filter(t -> t.getId().equals(test.getId()))
                        .findFirst()
                        .orElse(null);
                if (summary != null) {
                    return ResponseEntity.ok(summary);
                }
                // Nếu vẫn không tìm thấy, trả về thông tin cơ bản
                return ResponseEntity.ok(Collections.singletonMap("id", test.getId()));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating test: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ResponseEntity<?> updateTest(@PathVariable Long id, @RequestBody TestRequestDTO request) {
        Test test = testService.updateTest(id, request);

        if (Boolean.TRUE.equals(request.getAnalyzeWithAI())) {
            try {
                TestAnalysisResult analysis = testAIService.analyzeTest(test);
                testAIService.applyAnalysisResult(test, analysis);
            } catch (Exception e) {
                System.err.println("Test AI analysis failed for test " + test.getId() + ": " + e.getMessage());
            }
        }

        return ResponseEntity.ok(testService.getTestById(test.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ResponseEntity<?> deleteTest(@PathVariable Long id) {
        try {
            Account currentAccount = SecurityUtils.getAuthenticatedAccount();
            Test test = testRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Test not found"));
            
            // Admin có thể xóa bất kỳ bài kiểm tra nào
            // Teacher chỉ có thể xóa bài kiểm tra của chính mình
            if (!"ADMIN".equalsIgnoreCase(currentAccount.getRole())) {
                if (test.getTeacher() == null || !test.getTeacher().getId().equals(currentAccount.getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Bạn chỉ có thể xóa bài kiểm tra của chính mình");
                }
            }
            
            testService.deleteTest(id);
            return ResponseEntity.ok("Deleted Test ID: " + id);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + e.getMessage());
        }
    }
}