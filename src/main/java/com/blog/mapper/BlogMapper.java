package com.blog.mapper;

import com.blog.domain.BlogPostDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BlogMapper {

    // 게시글 등록
    int insert(BlogPostDto blog);

    // 게시글 상세 (작성자명 포함)
    BlogPostDto findByIdWithAuthor(@Param("id") Long id);

    // 게시글 목록
    List<BlogPostDto> findAllWithAuthor();

    // 게시글 수 (대시보드)
    int count();
}
