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
    public ResponseEntity<?> getAllLessons(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        List<LessonSummaryDTO> allLessons = lessonService.getAllLessons();
        
        if (page == null && size == null) {
            return ResponseEntity.ok(allLessons);
        }
        
        int pageNum = page != null ? page : 0;
        int sizeNum = size != null ? size : 10;
        int total = allLessons.size();
        int start = pageNum * sizeNum;
        int end = Math.min(start + sizeNum, total);
        List<LessonSummaryDTO> paginatedLessons = start < total 
                ? allLessons.subList(start, end)
                : new java.util.ArrayList<>();
        
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("lessons", paginatedLessons);
        response.put("total", total);
        response.put("page", pageNum);
        response.put("size", sizeNum);
        response.put("totalPages", (int) Math.ceil((double) total / sizeNum));
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LessonDetailDTO> getLessonDetails(@PathVariable Long id) {
        try {
            LessonDetailDTO lessonDto = lessonService.getLessonById(id);
            return ResponseEntity.ok(lessonDto);
        } catch (RuntimeException e) {
            System.err.println("Lỗi khi truy xuất thông tin chi tiết bài học cho ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            System.err.println("Lỗi không mong muốn khi truy xuất thông tin chi tiết bài học cho ID " + id + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ResponseEntity<?> createLesson(@RequestBody LessonRequestDTO request) {
        try {
            System.out.println("========================================");
            System.out.println("LessonController.createLesson - ENTRY POINT");
            System.out.println("Request received: name=" + request.getName() + 
                ", analyzeWithAI=" + request.getAnalyzeWithAI() + 
                ", lessonNumber=" + request.getLessonNumber() + 
                ", level=" + request.getLevel());
            System.out.println("Vocabularies count: " + (request.getVocabularies() != null ? request.getVocabularies().size() : 0));
            System.out.println("Grammars count: " + (request.getGrammars() != null ? request.getGrammars().size() : 0));
            System.out.println("Conversations count: " + (request.getConversations() != null ? request.getConversations().size() : 0));
            
            // Log authentication info
            try {
                org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
                if (auth != null) {
                    System.out.println("Authentication: " + auth.getName() + ", Authorities: " + auth.getAuthorities());
                } else {
                    System.err.println("WARNING: No authentication found in SecurityContext!");
                }
            } catch (Exception e) {
                System.err.println("Error getting authentication: " + e.getMessage());
            }
            
            var lesson = lessonService.createLesson(request);
            System.out.println("createLesson - Lesson created successfully: ID=" + lesson.getId());

            // Phân tích AI nếu được yêu cầu
            if (Boolean.TRUE.equals(request.getAnalyzeWithAI())) {
                System.out.println("createLesson - Starting AI analysis for lesson " + lesson.getId());
                try {
                    LessonAnalysisResult analysis = lessonAIService.analyzeLesson(lesson);
                    System.out.println("createLesson - AI analysis completed: difficulty=" + 
                        analysis.getDifficultyRating() + ", grammar=" + analysis.getGrammarWeight() + 
                        ", vocab=" + analysis.getVocabWeight() + ", listening=" + analysis.getListeningWeight());

                    if (isDefaultAnalysis(analysis)) {
                        System.out.println("createLesson - AI returned default values, using rule-based analysis");
                        analysis = lessonAIService.analyzeWithRules(lesson);
                    }

                    lessonAIService.applyAnalysisResult(lesson, analysis);
                    System.out.println("createLesson - AI analysis applied successfully");
                } catch (Exception e) {
                    System.err.println("createLesson - AI analysis failed for lesson " + lesson.getId() + ": " + e.getMessage());
                    e.printStackTrace();
                    // Vẫn tiếp tục với rule-based analysis
                    try {
                        LessonAnalysisResult fallbackAnalysis = lessonAIService.analyzeWithRules(lesson);
                        lessonAIService.applyAnalysisResult(lesson, fallbackAnalysis);
                        System.out.println("createLesson - Applied rule-based analysis as fallback");
                    } catch (Exception fallbackError) {
                        System.err.println("createLesson - Fallback analysis also failed: " + fallbackError.getMessage());
                    }
                }
            } else {
                System.out.println("createLesson - AI analysis not requested, skipping");
            }

            // Lấy lesson details
            LessonDetailDTO result = null;
            try {
                result = lessonService.getLessonById(lesson.getId());
                System.out.println("LessonController.createLesson - SUCCESS: Lesson ID=" + lesson.getId() + 
                    ", Name=" + result.getName());
            } catch (Exception e) {
                System.err.println("LessonController.createLesson - Error getting lesson details: " + e.getMessage());
                e.printStackTrace();
                // Tạo DTO đơn giản từ lesson entity
                result = new LessonDetailDTO();
                result.setId(lesson.getId());
                result.setName(lesson.getName());
                result.setLessonNumber(lesson.getLessonNumber());
                result.setLevel(lesson.getLevel());
            }
            
            // Log lesson details từ database
            try {
                Lesson savedLesson = lessonRepository.findById(lesson.getId()).orElse(null);
                if (savedLesson != null) {
                    System.out.println("LessonController.createLesson - Lesson details from DB: " +
                        "Difficulty=" + savedLesson.getDifficultyRating() +
                        ", GrammarWeight=" + savedLesson.getGrammarWeight() +
                        ", VocabWeight=" + savedLesson.getVocabWeight() +
                        ", ListeningWeight=" + savedLesson.getListeningWeight() +
                        ", IsActive=" + savedLesson.getIsActive());
                } else {
                    System.err.println("LessonController.createLesson - WARNING: Lesson not found in DB after creation! ID=" + lesson.getId());
                }
            } catch (Exception e) {
                System.err.println("LessonController.createLesson - Error loading lesson from DB: " + e.getMessage());
            }
            
            System.out.println("========================================");
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            System.err.println("========================================");
            System.err.println("LessonController.createLesson - RuntimeException: " + e.getMessage());
            e.printStackTrace();
            System.err.println("========================================");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Lỗi khi tạo bài học: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("========================================");
            System.err.println("LessonController.createLesson - Exception: " + e.getMessage());
            e.printStackTrace();
            System.err.println("========================================");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi máy chủ: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TEACHER')")
    public ResponseEntity<?> updateLesson(@PathVariable Long id, @RequestBody LessonRequestDTO request) {
        var lesson = lessonService.updateLesson(id, request);

        if (Boolean.TRUE.equals(request.getAnalyzeWithAI())) {
            try {
                System.out.println("Bắt đầu phân tích AI cho bài học ID: " + lesson.getId());
                LessonAnalysisResult analysis = lessonAIService.analyzeLesson(lesson);

                if (isDefaultAnalysis(analysis)) {
                    System.out.println("Kết quả phân tích AI là mặc định, chuyển sang phân tích theo quy tắc");
                    analysis = lessonAIService.analyzeWithRules(lesson);
                }

                lessonAIService.applyAnalysisResult(lesson, analysis);
                System.out.println("Phân tích AI hoàn tất cho bài học ID: " + lesson.getId());
            } catch (Exception e) {
                System.err.println("Phân tích AI đã thất bại trong bài học " + lesson.getId() + ": " + e.getMessage());
                e.printStackTrace();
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
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy bài học"));
            
            if (!"ADMIN".equalsIgnoreCase(currentAccount.getRole())) {
                if (lesson.getTeacher() == null || !lesson.getTeacher().getId().equals(currentAccount.getId())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body("Bạn chỉ có thể xóa bài học của chính mình");
                }
            }
            
            lessonService.deleteLesson(id);
            return ResponseEntity.ok("Xóa bài học có ID: " + id);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Lỗi: " + e.getMessage());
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
                        .body("Lỗi: questionId là bắt buộc");
            }
            if (submission.getSelectedOptionId() == null && 
                (submission.getTextAnswer() == null || submission.getTextAnswer().trim().isEmpty())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Lỗi: selectedOptionId hoặc textAnswer là bắt buộc");
            }

            PracticeSubmissionResponseDTO response = lessonService.submitPractice(id, submission);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Lỗi: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi máy chủ nội bộ: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/submit-answer")
    public ResponseEntity<?> submitAnswer(
            @PathVariable Long id,
            @RequestBody AnswerSubmissionDTO submission) {
        try {
            if (submission.getQuestionId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Lỗi: questionId là bắt buộc");
            }
            if (submission.getSelectedOptionId() == null && 
                (submission.getTextAnswer() == null || submission.getTextAnswer().trim().isEmpty())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Lỗi: selectedOptionId hoặc textAnswer là bắt buộc");
            }

            AnswerSubmissionResponseDTO response = lessonService.submitAnswer(id, submission);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Lỗi: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi máy chủ nội bộ: " + e.getMessage());
        }
    }

    private boolean isDefaultAnalysis(LessonAnalysisResult r) {
        if (r == null) return true;
        boolean diffDefault = r.getDifficultyRating() == null || r.getDifficultyRating() == 1500;
        boolean gwDefault = r.getGrammarWeight() == null || Math.abs(r.getGrammarWeight() - 0.33) < 0.0001;
        boolean vwDefault = r.getVocabWeight() == null || Math.abs(r.getVocabWeight() - 0.33) < 0.0001;
        boolean lwDefault = r.getListeningWeight() == null || Math.abs(r.getListeningWeight() - 0.34) < 0.0001;
        return diffDefault && gwDefault && vwDefault && lwDefault;
    }
}