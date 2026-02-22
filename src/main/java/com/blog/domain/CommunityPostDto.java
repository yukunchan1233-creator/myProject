package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 커뮤니티 게시글 (디시 스타일 익명): EMPLOYER/WORKER 갤러리, 익명 작성자 표시
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommunityPostDto {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    // 익명 표시명 (예: 작성자12345, 익명)
    private String anonymousAuthor;
    private String createdAtStr;
    private LocalDateTime createdAt;
    // EMPLOYER=채용자갤, WORKER=구직자갤
    private String communityType;
    private Integer viewCount;
}
