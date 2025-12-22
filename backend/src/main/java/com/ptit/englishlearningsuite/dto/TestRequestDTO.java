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

    @Data
    public static class QuestionRequestDTO {
        private String questionText;
        private String questionType;
        private String imageUrl;
        private List<AnswerOptionDTO> answerOptions;
    }
}