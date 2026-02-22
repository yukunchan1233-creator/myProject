package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 채용자용: 공고에 지원한 구직자 정보
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplicantDto {
    private Long applicationId;
    private Long userId;
    private String userName;
    private String phone;
    private String status;
    private LocalDateTime appliedAt;
}
