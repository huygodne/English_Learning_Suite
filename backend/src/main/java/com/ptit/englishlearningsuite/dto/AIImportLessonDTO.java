package com.ptit.englishlearningsuite.dto;

import lombok.Data;
import java.util.List;

@Data
public class AIImportLessonDTO {
    private String name;
    private int lessonNumber;
    private int level;
    private String description;
    private List<VocabularyItem> vocabularies;
    private List<GrammarItem> grammars;
    private List<ConversationItem> conversations;

    @Data
    public static class VocabularyItem {
        private String wordEnglish;
        private String phoneticSpelling;
        private String vietnameseMeaning;
        private String exampleSentenceEnglish;
        private String exampleSentenceVietnamese;
    }

    @Data
    public static class GrammarItem {
        private String ruleName; // Tên cấu trúc (ví dụ: Thì hiện tại đơn)
        private String explanationEnglish;
        private String explanationVietnamese;
        private String structure; // Công thức
    }

    @Data
    public static class ConversationItem {
        private String title;
        private List<Sentence> sentences;

        @Data
        public static class Sentence {
            private String characterName;
            private String textEnglish;
            private String textVietnamese;
        }
    }
}