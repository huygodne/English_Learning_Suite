package com.ptit.englishlearningsuite.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "classes")
@Getter
@Setter
@ToString
@EqualsAndHashCode(exclude = {"teacher", "classMembers"})
public class Classroom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "class_name", nullable = false)
    private String className;

    @Column(name = "class_code", nullable = false, unique = true, length = 6)
    private String classCode;

    /**
     * Giáo viên sở hữu lớp học này (phải có role TEACHER)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    @JsonIgnore
    private Account teacher;

    /**
     * Danh sách thành viên của lớp học
     */
    @OneToMany(mappedBy = "classroom", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<ClassMember> classMembers;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Thông báo/lời nhắn từ giáo viên cho lớp học
     */
    @Column(name = "announcement", columnDefinition = "TEXT")
    private String announcement;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}

