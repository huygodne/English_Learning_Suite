package com.ptit.englishlearningsuite.entity;

// Bỏ import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode; // Thêm import
import lombok.Getter; // Thêm import
import lombok.Setter; // Thêm import
import lombok.ToString; // Thêm import
import java.util.Set;

@Entity
@Table(name = "lessons")
@Getter
@Setter
@ToString
@EqualsAndHashCode(exclude = {"vocabularies", "grammars", "conversations", "practiceQuestions", "teacher", "classroom"}) // Loại trừ các thuộc tính gây lặp
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int lessonNumber;
    private int level;
    private String name;
    private String audioUrl;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "is_private")
    private Boolean isPrivate = false;
    

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    @JsonIgnore
    private Account teacher;
    

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "classroom_id")
    @JsonIgnore
    private Classroom classroom;
    
    @Column(name = "difficulty_rating")
    private Integer difficultyRating = 1500;
    
    @Column(name = "grammar_weight")
    private Double grammarWeight = 0.33;
    
    @Column(name = "vocab_weight")
    private Double vocabWeight = 0.33;
    
    @Column(name = "listening_weight")
    private Double listeningWeight = 0.34;
    
    @Column(name = "total_attempts")
    private Long totalAttempts = 0L;
    
    @Column(name = "total_correct_answers")
    private Long totalCorrectAnswers = 0L;

    @OneToMany(mappedBy = "lesson", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Set<Vocabulary> vocabularies;

    @OneToMany(mappedBy = "lesson", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Set<Grammar> grammars;

    @OneToMany(mappedBy = "lesson", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Set<Conversation> conversations;

    @OneToMany(mappedBy = "lesson", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Set<Question> practiceQuestions;
    
    @PrePersist
    @PreUpdate
    private void validate() {
        if (totalAttempts == null) {
            totalAttempts = 0L;
        }
        if (totalCorrectAnswers == null) {
            totalCorrectAnswers = 0L;
        }
        if (totalAttempts < 0) {
            throw new IllegalArgumentException("total_attempts cannot be negative");
        }
        if (totalCorrectAnswers < 0) {
            throw new IllegalArgumentException("total_correct_answers cannot be negative");
        }
        if (totalCorrectAnswers > totalAttempts) {
            throw new IllegalArgumentException("total_correct_answers cannot exceed total_attempts");
        }
    }
}