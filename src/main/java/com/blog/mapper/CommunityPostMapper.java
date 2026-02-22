package com.blog.mapper;

import com.blog.domain.CommunityPostDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommunityPostMapper {

    int insert(CommunityPostDto dto);

    List<CommunityPostDto> findByCommunityType(@Param("communityType") String communityType);

    CommunityPostDto findByIdAndType(@Param("id") Long id, @Param("communityType") String communityType);

    int incrementViewCount(@Param("id") Long id);
}
