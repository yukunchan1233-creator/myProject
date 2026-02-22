package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// comment 테이블 매핑 DTO
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentPostDto {
    private Long id;
    private Long blogId;
    private Long userId;
    private String content;
    private LocalDateTime createdAt;

    // JOIN 결과용
    private String authorName;
    private String blogTitle;
}
