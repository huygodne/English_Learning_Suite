package com.ptit.englishlearningsuite.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ClassMemberDTO {
    private Long accountId;
    private String fullName;
    private String username;
    private LocalDateTime joinedAt;
    private Integer eloRating;
}
