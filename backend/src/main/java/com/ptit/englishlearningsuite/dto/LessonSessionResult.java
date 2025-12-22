package com.ptit.englishlearningsuite.dto;

import lombok.Data;

/**
 * DTO chứa kết quả của một session làm bài học
 * Sử dụng để cập nhật Elo và Proficiency sau khi hoàn thành bài học
 */
@Data
public class LessonSessionResult {
    /**
     * ID của bài học
     */
    private Long lessonId;
    
    /**
     * ID của người dùng
     */
    private Long userId;
    
    /**
     * Tổng số câu hỏi trong bài học
     */
    private Integer totalQuestions;
    
    /**
     * Số câu trả lời đúng
     */
    private Integer correctAnswers;
    
    /**
     * Tính actualScore (tỷ lệ đúng) từ correctAnswers và totalQuestions
     * @return actualScore trong khoảng [0.0, 1.0]
     */
    public double getActualScore() {
        if (totalQuestions == null || totalQuestions == 0) {
            return 0.0;
        }
        if (correctAnswers == null) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, (double) correctAnswers / totalQuestions));
    }
}

