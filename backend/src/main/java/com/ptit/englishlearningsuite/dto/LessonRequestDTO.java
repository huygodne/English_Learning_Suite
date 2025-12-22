package com.ptit.englishlearningsuite.dto;

import lombok.Data;
import java.util.List;

@Data
public class LessonRequestDTO {
    private String name;
    private int lessonNumber;
    private int level;
    private String audioUrl;

    private List<VocabularyDTO> vocabularies;
    private List<GrammarDTO> grammars;

    private List<ConversationRequestDTO> conversations;

    /**
     * Nếu true: sau khi tạo/cập nhật bài học, backend sẽ gọi LessonAIService
     * để phân tích và cập nhật difficulty_rating + weights cho bài học.
     * Nếu false hoặc null: giữ logic cũ (giá trị mặc định từ DB/SQL).
     */
    private Boolean analyzeWithAI;

    @Data
    public static class ConversationRequestDTO {
        private String title;
        private String audioUrl;
        private List<SentenceRequestDTO> sentences;
    }

    @Data
    public static class SentenceRequestDTO {
        private String characterName;
        private String textEnglish;
        private String textVietnamese;
    }
}