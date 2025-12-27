package com.ptit.englishlearningsuite.dto;

import lombok.Data;

@Data
public class TestSummaryDTO {
    private Long id;
    private String name;
    private int level;
    private Boolean isPrivate;
    private String teacherName;
}