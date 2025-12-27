package com.ptit.englishlearningsuite.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClassroomDTO {
    private Long id;
    private String className;
    private String classCode;
    private Long teacherId;
    private String teacherFullName;
    private LocalDateTime createdAt;
    private Integer memberCount;
    private String announcement;
}

