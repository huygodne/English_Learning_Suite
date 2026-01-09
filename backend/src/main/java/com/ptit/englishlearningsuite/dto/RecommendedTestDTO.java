package com.ptit.englishlearningsuite.dto;

import lombok.Data;

@Data
public class RecommendedTestDTO {
    private Long id;
    private int level;
    private String name;
    
    private Integer difficultyRating;
    private Double similarity;
}

