package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// user 테이블 매핑 DTO
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String username;
    private String password;
    private String name;
    private String email;
    private String phone;
    private String roleType;
    private Boolean enabled;
    private String workplaceName;
    private String businessNumber;
    private String address;
    private String addressDetail;
    private String bankName;
    private String accountNumber;
    private String accountHolder;
    private LocalDateTime createdAt;
}
