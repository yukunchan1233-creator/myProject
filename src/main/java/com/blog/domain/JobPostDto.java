package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

// job_post 테이블 매핑 DTO
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobPostDto {
    private Long id;
    private Long userId;
    private String title;
    private String workplaceName;
    private String address;
    private String addressDetail;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer recruitCount;
    private LocalDate workStartDate;
    private LocalDate workEndDate;
    private String workDays;
    private LocalTime workStartTime;
    private LocalTime workEndTime;
    private LocalTime breakStartTime;
    private LocalTime breakEndTime;
    private String wageType;
    private Integer wageAmount;
    private LocalDate postingStartDate;
    private LocalDate postingEndDate;
    private String workContent;
    private String qualification;
    private String requirements;
    private String precautions;
    private String logoPath;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // JOIN 결과용 - user 테이블에서
    private String employerName;
    private String employerPhone;
    // 채용자 매장/로고 (user_file STORE_LOGO)
    private String employerLogoStoredName;
}
