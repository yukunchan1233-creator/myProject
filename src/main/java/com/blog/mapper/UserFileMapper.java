package com.blog.mapper;

import com.blog.domain.UserFileDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserFileMapper {

    int insert(UserFileDto dto);

    // 채용자 매장/로고: user_id + file_type 으로 1건 조회
    UserFileDto findByUserIdAndFileType(@Param("userId") Long userId, @Param("fileType") String fileType);

    // 기존 같은 타입 파일 삭제 (교체 시)
    int deleteByUserIdAndFileType(@Param("userId") Long userId, @Param("fileType") String fileType);
}
