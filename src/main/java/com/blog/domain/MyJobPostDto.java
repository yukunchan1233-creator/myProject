package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// 채용자 마이페이지: 내 공고 요약 + 지원자 수
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MyJobPostDto {
    private Long id;
    private String title;
    private String workplaceName;
    private LocalDate workStartDate;
    private LocalDate workEndDate;
    private LocalTime workStartTime;
    private LocalTime workEndTime;
    private Integer applicantCount;
    private LocalDateTime createdAt;
}
