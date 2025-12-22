package com.ptit.englishlearningsuite.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * DTO chứa kết quả phân tích bài kiểm tra từ AI.
 * Hiện tại chỉ cần difficulty_rating.
 */
@Data
public class TestAnalysisResult {

    @JsonProperty("difficulty_rating")
    private Integer difficultyRating;
}


