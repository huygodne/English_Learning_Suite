package com.ptit.englishlearningsuite.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@ToString
@EqualsAndHashCode(exclude = {"lessonProgresses", "testProgresses", "ownedClassrooms", "classMemberships"})
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String email;

    private String fullName;

    private String phoneNumber;

    /**
     * Tập progress có tham chiếu ngược lại Account và Lesson.
     * Khi serialize Account trực tiếp sang JSON rất dễ gây vòng lặp sâu.
     * Ẩn field này khỏi JSON vì các API đang dùng DTO riêng cho progress.
     */
    @OneToMany(mappedBy = "account")
    @JsonIgnore
    private Set<LessonProgress> lessonProgresses;

    @OneToMany(mappedBy = "account")
    @JsonIgnore
    private Set<TestProgress> testProgresses;

    @Column(nullable = false)
    private String role;

    /**
     * Danh sách các lớp học do giáo viên này sở hữu
     */
    @OneToMany(mappedBy = "teacher", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<Classroom> ownedClassrooms;

    /**
     * Danh sách các lớp học mà người dùng này tham gia (với vai trò là học sinh)
     */
    @OneToMany(mappedBy = "account", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<ClassMember> classMemberships;

    @Column(name = "elo_rating")
    private Integer eloRating = 1000;

    @Column(name = "grammar_proficiency")
    private Double grammarProficiency = 0.0;

    @Column(name = "vocab_proficiency")
    private Double vocabProficiency = 0.0;

    @Column(name = "listening_proficiency")
    private Double listeningProficiency = 0.0;
    
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        // Khởi tạo giá trị mặc định cho recommendation system
        if (eloRating == null) {
            eloRating = 1000;
        }
        if (grammarProficiency == null) {
            grammarProficiency = 0.0;
        }
        if (vocabProficiency == null) {
            vocabProficiency = 0.0;
        }
        if (listeningProficiency == null) {
            listeningProficiency = 0.0;
        }
    }
}