package com.ptit.englishlearningsuite.dto;

import lombok.Data;

/**
 * DTO for answer submission response
 */
@Data
public class AnswerSubmissionResponseDTO {
    private boolean correct;
    private int newElo;
    private int eloChange;
    private String explanation;
    private String correctAnswer;
}

