package com.ptit.englishlearningsuite.controller;

import com.ptit.englishlearningsuite.dto.*;
import com.ptit.englishlearningsuite.dto.LessonAnalysisResult;
import com.ptit.englishlearningsuite.entity.Account;
import com.ptit.englishlearningsuite.entity.Lesson;
import com.ptit.englishlearningsuite.repository.LessonRepository;
import com.ptit.englishlearningsuite.service.LessonAIService;
import com.ptit.englishlearningsuite.service.LessonService;
import com.ptit.englishlearningsuite.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@CrossOrigin(origins = "*")
public class LessonController {

    @Autowired
    private LessonService lessonService;

    @Autowired
    private LessonAIService lessonAIService;

    @Autowired
    private LessonRepository lessonRepository;

    @GetMapping
    public List<LessonSummaryDTO> getAllLessons() {
        return lessonService.getAllLessons();
    }

    @GetMapping("/{id}")
    public ResponseEntity<LessonDetailDTO> getLessonDetails(@PathVariable Long id) {
        try {
            LessonDetailDTO lessonDto = lessonService.getLessonById(id);
            return ResponseEntity.ok(lessonDto);
        } catch (RuntimeException e) {
            // Log error for debugging
            System.err.println("Error fetching lesson details for ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            // Catch any other exceptions (e.g., SQLException, DataAccessException)
            System.err.println("Unexpected error fetching lesson details for ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ResponseEntity<?> createLesson(@RequestBody LessonRequestDTO request) {
        var lesson = lessonService.createLesson(request);

        // Nếu admin chọn phân tích AI, chạy LessonAIService và áp dụng kết quả
        if (Boolean.TRUE.equals(request.getAnalyzeWithAI())) {
            try {
                LessonAnalysisResult analysis = lessonAIService.analyzeLesson(lesson);

                // Nếu kết quả trùng với default (1500 / 0.33/0.33/0.34) thì ép dùng rule-based
                if (isDefaultAnalysis(analysis)) {
                    analysis = lessonAIService.analyzeWithRules(lesson);
                }

                lessonAIService.applyAnalysisResult(lesson, analysis);
            } catch (Exception e) {
                // Không làm fail request tạo bài học, chỉ log lỗi AI
                System.err.println("AI analysis failed for lesson " + lesson.getId() + ": " + e.getMessage());
            }
        }

        return ResponseEntity.ok(lessonService.getLessonById(lesson.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ResponseEntity<?> updateLesson(@PathVariable Long id, @RequestBody LessonRequestDTO request) {
        var lesson = lessonService.updateLesson(id, request);

        if (Boolean.TRUE.equals(request.getAnalyzeWithAI())) {
            try {
                LessonAnalysisResult analysis = lessonAIService.analyzeLesson(lesson);

                if (isDefaultAnalysis(analysis)) {
                    analysis = lessonAIService.analyzeWithRules(lesson);
                }

                lessonAIService.applyAnalysisResult(lesson, analysis);
            } catch (Exception e) {
                System.err.println("AI analysis failed for lesson " + lesson.getId() + ": " + e.getMessage());
            }
        }

        return ResponseEntity.ok(lessonService.getLessonById(lesson.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ResponseEntity<?> deleteLesson(@PathVariable Long id) {
        try {
            Account currentAccount = SecurityUtils.getAuthenticatedAccount();
            Lesson lesson = lessonRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Lesson not found"));
            
            // Admin có thể xóa bất kỳ bài học nào
            // Teacher chỉ có thể xóa bài học của chính mình
            if (!"ADMIN".equalsIgnoreCase(currentAccount.getRole())) {
                if (lesson.getTeacher() == null || !lesson.getTeacher().getId().equals(currentAccount.getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Bạn chỉ có thể xóa bài học của chính mình");
                }
            }
            
            lessonService.deleteLesson(id);
            return ResponseEntity.ok("Deleted Lesson ID: " + id);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/submit-practice")
    public ResponseEntity<?> submitPractice(
            @PathVariable Long id,
            @RequestBody PracticeSubmissionDTO submission) {
        try {
            // Validate input
            if (submission.getQuestionId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error: questionId is required");
            }
            if (submission.getSelectedOptionId() == null && 
                (submission.getTextAnswer() == null || submission.getTextAnswer().trim().isEmpty())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error: selectedOptionId or textAnswer is required");
            }

            PracticeSubmissionResponseDTO response = lessonService.submitPractice(id, submission);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal server error: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/submit-answer")
    public ResponseEntity<?> submitAnswer(
            @PathVariable Long id,
            @RequestBody AnswerSubmissionDTO submission) {
        try {
            if (submission.getQuestionId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error: questionId is required");
            }
            if (submission.getSelectedOptionId() == null && 
                (submission.getTextAnswer() == null || submission.getTextAnswer().trim().isEmpty())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Error: selectedOptionId or textAnswer is required");
            }

            AnswerSubmissionResponseDTO response = lessonService.submitAnswer(id, submission);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Error: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal server error: " + e.getMessage());
        }
    }

    /**
     * Kiểm tra kết quả phân tích có phải giá trị mặc định hay không.
     * Nếu difficulty=1500 và weights=0.33/0.33/0.34 thì coi như chưa thay đổi.
     */
    private boolean isDefaultAnalysis(LessonAnalysisResult r) {
        if (r == null) return true;
        boolean diffDefault = r.getDifficultyRating() == null || r.getDifficultyRating() == 1500;
        boolean gwDefault = r.getGrammarWeight() == null || Math.abs(r.getGrammarWeight() - 0.33) < 0.0001;
        boolean vwDefault = r.getVocabWeight() == null || Math.abs(r.getVocabWeight() - 0.33) < 0.0001;
        boolean lwDefault = r.getListeningWeight() == null || Math.abs(r.getListeningWeight() - 0.34) < 0.0001;
        return diffDefault && gwDefault && vwDefault && lwDefault;
    }
}