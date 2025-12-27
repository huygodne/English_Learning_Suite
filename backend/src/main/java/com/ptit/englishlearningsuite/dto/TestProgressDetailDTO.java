package com.ptit.englishlearningsuite.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TestProgressDetailDTO {
    private Long id;
    private Long accountId;
    private String username;
    private String fullName;
    private Long testId;
    private String testName;
    private int score;
    private Integer timeSpentSeconds;
    private LocalDateTime completedAt;
    private Integer eloRating;
}


