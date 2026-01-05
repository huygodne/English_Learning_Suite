package com.ptit.englishlearningsuite.dto;

import lombok.Data;

@Data
public class PracticeSubmissionDTO {
    private Long questionId;
    private Long selectedOptionId;
    private String textAnswer;
}

