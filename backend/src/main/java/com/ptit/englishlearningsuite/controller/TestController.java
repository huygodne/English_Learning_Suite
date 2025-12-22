package com.ptit.englishlearningsuite.controller;

import com.ptit.englishlearningsuite.dto.*;
import com.ptit.englishlearningsuite.entity.Test;
import com.ptit.englishlearningsuite.service.TestAIService;
import com.ptit.englishlearningsuite.service.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tests")
public class TestController {

    @Autowired
    private TestService testService;

    @Autowired
    private TestAIService testAIService;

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
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createTest(@RequestBody TestRequestDTO request) {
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

        return ResponseEntity.ok(testService.getTestById(test.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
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
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteTest(@PathVariable Long id) {
        testService.deleteTest(id);
        return ResponseEntity.ok("Deleted Test ID: " + id);
    }
}