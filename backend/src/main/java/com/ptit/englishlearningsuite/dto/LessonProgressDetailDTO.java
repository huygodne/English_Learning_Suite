package com.ptit.englishlearningsuite.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LessonProgressDetailDTO {
    private Long id;
    private Long accountId;
    private String username;
    private String fullName;
    private Long lessonId;
    private String lessonName;
    private int score;
    private boolean isCompleted;
    private Integer timeSpentSeconds;
    private LocalDateTime completedAt;
    private Integer eloRating;
}


