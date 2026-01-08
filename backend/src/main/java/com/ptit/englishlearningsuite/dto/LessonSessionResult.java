package com.ptit.englishlearningsuite.dto;

import lombok.Data;

@Data
public class LessonSessionResult {
    private Long lessonId;

    private Long userId;

    private Integer totalQuestions;

    private Integer correctAnswers;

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

