package com.ptit.englishlearningsuite.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClassroomLeaderboardDTO {
    private Long accountId;
    private String fullName;
    private String username;
    private LocalDateTime joinedAt;
    
    private Integer eloRating;
    
    private Long totalXp;
    private Integer currentLevel;
    private Integer completedLessons;
    private Integer completedTests;
    private Double averageTestScore;
    private Integer currentStreak;
    private Integer longestStreak;
    
    private Long lessonTimeSpentSeconds;
    private Long testTimeSpentSeconds;
}

