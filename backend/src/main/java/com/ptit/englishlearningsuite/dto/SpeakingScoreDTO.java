package com.ptit.englishlearningsuite.dto;

import lombok.Data;

@Data
public class SpeakingScoreDTO {
    private Long lessonId;
    private Long conversationId; // Có thể giữ để log, dù không lưu vào DB
    private Integer score;
}