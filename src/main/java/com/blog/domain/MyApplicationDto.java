package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// 마이페이지 지원목록/근무이력용 DTO (job_application + job_post JOIN)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MyApplicationDto {
    private Long applicationId;
    private Long jobPostId;
    private String status;
    private LocalDateTime appliedAt;

    private String workplaceName;
    private String title;
    private LocalDate workStartDate;
    private LocalDate workEndDate;
    private LocalTime workStartTime;
    private LocalTime workEndTime;
    private String wageType;
    private Integer wageAmount;
}
