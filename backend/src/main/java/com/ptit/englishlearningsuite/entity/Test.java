package com.ptit.englishlearningsuite.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.util.Set;

@Entity
@Table(name = "tests")
@Getter
@Setter
@ToString
@EqualsAndHashCode(exclude = {"questions", "teacher", "classroom"})
public class Test {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int level;
    private String audioUrl;
    
    @Column(name = "difficulty_rating")
    private Integer difficultyRating = 1500;

    @Column(name = "is_private")
    private Boolean isPrivate = false;
    
    /**
     * Giáo viên sở hữu bài thi này (null nếu là bài thi công khai)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    @JsonIgnore
    private Account teacher;
    
    /**
     * Lớp học mà bài kiểm tra này thuộc về (null nếu là bài kiểm tra công khai hoặc không gán lớp cụ thể)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "classroom_id")
    @JsonIgnore
    private Classroom classroom;

    @OneToMany(mappedBy = "test", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Question> questions;
}