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
// THAY THẾ @Data BẰNG CÁC ANNOTATION SAU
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
    
    /**
     * Giáo viên sở hữu bài học này (null nếu là bài học công khai)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    @JsonIgnore
    private Account teacher;
    
    /**
     * Lớp học mà bài học này thuộc về (null nếu là bài học công khai hoặc không gán lớp cụ thể)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "classroom_id")
    @JsonIgnore
    private Classroom classroom;
    
    // =================================================================
    // HYBRID RECOMMENDATION SYSTEM FIELDS
    // =================================================================
    
    /**
     * Difficulty Rating: Độ khó của bài học (Elo rating của bài học)
     * Giá trị mặc định: 1500 (mức trung bình)
     * Được cập nhật động dựa trên kết quả của người học
     */
    @Column(name = "difficulty_rating")
    private Integer difficultyRating = 1500;
    
    /**
     * Grammar Weight: Trọng số ngữ pháp của bài học (0.0 - 1.0)
     * Tổng 3 weight (grammar + vocab + listening) nên bằng 1.0
     */
    @Column(name = "grammar_weight")
    private Double grammarWeight = 0.33;
    
    /**
     * Vocabulary Weight: Trọng số từ vựng của bài học (0.0 - 1.0)
     */
    @Column(name = "vocab_weight")
    private Double vocabWeight = 0.33;
    
    /**
     * Listening Weight: Trọng số nghe hiểu của bài học (0.0 - 1.0)
     */
    @Column(name = "listening_weight")
    private Double listeningWeight = 0.34;
    
    // =================================================================
    // TRACKING FIELDS FOR SELF-CALIBRATION
    // =================================================================
    
    /**
     * Total Attempts: Tổng số lần người dùng làm bài học này
     * Được sử dụng để tính pass rate cho self-calibration
     */
    @Column(name = "total_attempts")
    private Long totalAttempts = 0L;
    
    /**
     * Total Correct Answers: Tổng số câu trả lời đúng
     * Được sử dụng để tính pass rate cho self-calibration
     */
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
    
    // =================================================================
    // VALIDATION
    // =================================================================
    
    /**
     * Validate tracking fields trước khi persist/update
     */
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