package com.ptit.englishlearningsuite.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * DTO chứa kết quả phân tích bài học từ AI
 * Sử dụng bởi LessonAIService để lưu difficulty rating và weights
 */
@Data
public class LessonAnalysisResult {
    /**
     * Difficulty Rating: Độ khó của bài học (1000-2500)
     * Map từ field snake_case mà Gemini trả về.
     */
    @JsonProperty("difficulty_rating")
    private Integer difficultyRating;
    
    /**
     * Grammar Weight: Trọng số ngữ pháp (0.0 - 1.0)
     */
    @JsonProperty("grammar_weight")
    private Double grammarWeight;
    
    /**
     * Vocabulary Weight: Trọng số từ vựng (0.0 - 1.0)
     */
    @JsonProperty("vocab_weight")
    private Double vocabWeight;
    
    /**
     * Listening Weight: Trọng số nghe hiểu (0.0 - 1.0)
     */
    @JsonProperty("listening_weight")
    private Double listeningWeight;
    
    /**
     * Validate weights có tổng bằng 1.0 không
     * @return true nếu hợp lệ, false nếu không
     */
    public boolean isValid() {
        if (grammarWeight == null || vocabWeight == null || listeningWeight == null) {
            return false;
        }
        double sum = grammarWeight + vocabWeight + listeningWeight;
        return Math.abs(sum - 1.0) < 0.01; // Cho phép sai số 0.01
    }
    
    /**
     * Normalize weights để đảm bảo tổng bằng 1.0
     */
    public void normalize() {
        if (grammarWeight == null) grammarWeight = 0.33;
        if (vocabWeight == null) vocabWeight = 0.33;
        if (listeningWeight == null) listeningWeight = 0.34;
        
        double sum = grammarWeight + vocabWeight + listeningWeight;
        if (sum > 0) {
            grammarWeight = grammarWeight / sum;
            vocabWeight = vocabWeight / sum;
            listeningWeight = listeningWeight / sum;
        }
    }
}

