package com.blog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentDto {
    private Long id;
    private Long blogId;
    private String content;
    private String authorName;
    private String createdAtStr;
    private String blogTitle;  // 관리자 댓글 목록용
}
