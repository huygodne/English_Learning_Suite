package com.ptit.englishlearningsuite.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "questions")
@Getter
@Setter
@ToString
@EqualsAndHashCode(exclude = {"test", "lesson", "answerOptions"})
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "test_id", nullable = true)
    @JsonIgnore
    private Test test;

    @ManyToOne
    @JoinColumn(name = "lesson_id", nullable = true)
    @JsonIgnore
    private Lesson lesson;

    private String questionText;
    private String questionType;
    private String imageUrl;
    private String explanation;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL)
    private Set<AnswerOption> answerOptions = new HashSet<>();
}