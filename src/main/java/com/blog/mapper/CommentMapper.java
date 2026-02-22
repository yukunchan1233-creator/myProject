package com.blog.mapper;

import com.blog.domain.CommentPostDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {

    // 댓글 등록
    int insert(CommentPostDto comment);

    // 블로그별 댓글 목록 (작성자명 포함)
    List<CommentPostDto> findByBlogIdWithAuthor(@Param("blogId") Long blogId);

    // 전체 댓글 목록 - 관리자 (블로그 제목, 작성자명 포함)
    List<CommentPostDto> findAllForAdmin();

    // 댓글 삭제
    int deleteById(@Param("id") Long id);

    // 댓글 수 (대시보드)
    int count();
}
