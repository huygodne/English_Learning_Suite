package com.ptit.englishlearningsuite.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;


@Data
public class TestAnalysisResult {

    @JsonProperty("difficulty_rating")
    private Integer difficultyRating;
}


