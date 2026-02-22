package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// 공고 목록/상세 뷰용 DTO (Mapper 결과 매핑)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDto {
    private Long id;
    private String workplaceName;
    private String title;
    private String address;
    private String addressDetail;
    private String workDateStr;   // "2/15 (토)"
    private String workTimeStr;   // "09:00 ~ 18:00"
    private String wageStr;       // "일급 15,000엔"
    private String timeAgo;       // "3시간 전"
    private String taskSummary;   // "물류 보조, 재고 정리"
    private String workContent;
    private String qualification;
    private String requirements;
    private String precautions;
    private String employerName;
    private String employerPhone;
    private String region;  // 구 이름 (지도 호버 시 필터용)
    private String logoUrl;  // 매장/로고 이미지 URL (/files/xxx)
}
