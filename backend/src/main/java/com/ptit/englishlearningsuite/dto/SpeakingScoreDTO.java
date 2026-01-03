package com.ptit.englishlearningsuite.dto;

import lombok.Data;

@Data
public class SpeakingScoreDTO {
    private Long lessonId;
    private Long conversationId;
    private Integer score;
}