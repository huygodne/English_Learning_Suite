package com.ptit.englishlearningsuite.dto;

import lombok.Data;
import java.util.List;

@Data
public class TestRequestDTO {
    private String name;
    private int level;
    private String audioUrl;

    private List<QuestionRequestDTO> questions;

    /**
     * Nếu true: sau khi tạo/cập nhật test, backend sẽ gọi TestAIService
     * để phân tích và cập nhật difficulty_rating cho bài kiểm tra.
     */
    private Boolean analyzeWithAI;

    /**
     * Nếu true: bài kiểm tra chỉ hiển thị cho học sinh trong các lớp của giáo viên tạo bài kiểm tra.
     * Nếu false hoặc null: bài kiểm tra công khai cho tất cả người dùng.
     */
    private Boolean isPrivate;
    
    /**
     * ID của lớp học mà bài kiểm tra này thuộc về (null nếu là bài kiểm tra công khai hoặc không gán lớp cụ thể)
     */
    private Long classroomId;

    @Data
    public static class QuestionRequestDTO {
        private String questionText;
        private String questionType;
        private String imageUrl;
        private List<AnswerOptionDTO> answerOptions;
    }
}