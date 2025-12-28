package com.ptit.englishlearningsuite.dto;

import lombok.Data;
import java.util.List;

@Data
public class ClassStatisticsDTO {
    private Long classId;
    private String className;
    private String classCode;
    private Integer totalStudents;
    private Integer totalLessonsCompleted;
    private Integer totalTestsCompleted;
    private Double averageScore;
    private List<StudentStatisticsDTO> students;
    
    @Data
    public static class StudentStatisticsDTO {
        private Long accountId;
        private String username;
        private String fullName;
        private Integer lessonsCompleted;
        private Integer testsCompleted;
        private Double averageScore;
        private Integer eloRating;
    }
}


