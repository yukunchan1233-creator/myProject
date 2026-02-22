package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// 채용자 정보 - 공고 등록 시 자동 입력용
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployerDto {
    private String name;
    private String phone;
    private String workplaceName;
    private String address;
}
