package com.blog.mapper;

import com.blog.domain.CommunityCommentDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommunityCommentMapper {

    int insert(CommunityCommentDto dto);

    List<CommunityCommentDto> findByPostId(@Param("postId") Long postId);
}
