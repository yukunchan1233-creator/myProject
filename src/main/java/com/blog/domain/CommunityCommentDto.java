package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 커뮤니티 댓글 (익명)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommunityCommentDto {
    private Long id;
    private Long postId;
    private Long userId;
    private String content;
    // 익명 표시명
    private String anonymousAuthor;
    private String createdAtStr;
    private LocalDateTime createdAt;
}
