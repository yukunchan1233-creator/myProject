package com.blog.mapper;

import com.blog.domain.UserDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    // 회원 등록
    int insert(UserDto user);

    // username으로 회원 조회 (로그인용)
    UserDto findByUsername(@Param("username") String username);

    // id로 회원 조회
    UserDto findById(@Param("id") Long id);

    // 회원 목록 (관리자)
    List<UserDto> findAll();

    // 회원 수 (대시보드)
    int count();

    // 회원 정보 수정 (아이디 제외)
    int update(UserDto user);
}
