package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// user_file 테이블 (회원 첨부파일: 이력서 등)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserFileDto {
    private Long id;
    private Long userId;
    private String fileType;
    private String originalName;
    private String storedName;
    private String filePath;
    private LocalDateTime createdAt;
}
