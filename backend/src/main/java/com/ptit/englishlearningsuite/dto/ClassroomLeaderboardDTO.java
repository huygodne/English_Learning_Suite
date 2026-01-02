package com.ptit.englishlearningsuite.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * DTO cho bảng xếp hạng lớp học với đầy đủ thông tin XP và ELO
 */
@Data
public class ClassroomLeaderboardDTO {
    private Long accountId;
    private String fullName;
    private String username;
    private LocalDateTime joinedAt;
    
    // ELO Rating
    private Integer eloRating;
    
    // XP và thống kê
    private Long totalXp;
    private Integer currentLevel;
    private Integer completedLessons;
    private Integer completedTests;
    private Double averageTestScore;
    private Integer currentStreak;
    private Integer longestStreak;
    
    // Thời gian học tập
    private Long lessonTimeSpentSeconds;
    private Long testTimeSpentSeconds;
}

