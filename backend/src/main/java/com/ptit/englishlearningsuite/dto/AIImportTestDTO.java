package com.ptit.englishlearningsuite.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class AIImportTestDTO {
    private String name;
    private int level;
    private List<AIQuestion> questions;

    @Data
    public static class AIQuestion {
        private String questionText;
        private String questionType; // SINGLE_CHOICE hoặc MULTIPLE_CHOICE
        private List<AIAnswer> answerOptions;
    }

    @Data
    public static class AIAnswer {
        private String optionText;
        @JsonProperty("isCorrect")
        private boolean isCorrect;
    }
}