package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// job_task 테이블 매핑 DTO
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobTaskDto {
    private Long id;
    private Long jobPostId;
    private Integer taskOrder;
    private String taskContent;
}
