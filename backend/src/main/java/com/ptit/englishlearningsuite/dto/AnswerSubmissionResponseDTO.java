package com.ptit.englishlearningsuite.dto;

import lombok.Data;

@Data
public class AnswerSubmissionResponseDTO {
    private boolean correct;
    private int newElo;
    private int eloChange;
    private String explanation;
    private String correctAnswer;
}

