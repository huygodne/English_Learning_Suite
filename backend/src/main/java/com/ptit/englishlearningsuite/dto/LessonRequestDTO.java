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

    /**
     * Nếu true: bài học chỉ hiển thị cho học sinh trong các lớp của giáo viên tạo bài học.
     * Nếu false hoặc null: bài học công khai cho tất cả người dùng.
     */
    private Boolean isPrivate;
    
    /**
     * ID của lớp học mà bài học này thuộc về (null nếu là bài học công khai hoặc không gán lớp cụ thể)
     */
    private Long classroomId;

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