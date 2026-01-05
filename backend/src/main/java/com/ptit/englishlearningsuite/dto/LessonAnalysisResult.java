package com.ptit.englishlearningsuite.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class LessonAnalysisResult {
    @JsonProperty("difficulty_rating")
    private Integer difficultyRating;

    @JsonProperty("grammar_weight")
    private Double grammarWeight;

    @JsonProperty("vocab_weight")
    private Double vocabWeight;

    @JsonProperty("listening_weight")
    private Double listeningWeight;

    public boolean isValid() {
        if (grammarWeight == null || vocabWeight == null || listeningWeight == null) {
            return false;
        }
        double sum = grammarWeight + vocabWeight + listeningWeight;
        return Math.abs(sum - 1.0) < 0.01; // Cho phép sai số 0.01
    }

    public void normalize() {
        if (grammarWeight == null) grammarWeight = 0.33;
        if (vocabWeight == null) vocabWeight = 0.33;
        if (listeningWeight == null) listeningWeight = 0.34;
        
        double sum = grammarWeight + vocabWeight + listeningWeight;
        if (sum > 0) {
            grammarWeight = grammarWeight / sum;
            vocabWeight = vocabWeight / sum;
            listeningWeight = listeningWeight / sum;
        }
    }
}

