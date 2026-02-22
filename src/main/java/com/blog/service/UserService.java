package com.blog.service;

import com.blog.domain.UserDto;
import com.blog.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    // 회원가입
    @Transactional
    public Long register(UserDto dto) {
        if (userMapper.findByUsername(dto.getUsername()) != null) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }
        dto.setPassword(passwordEncoder.encode(dto.getPassword()));
        dto.setEnabled(true);
        userMapper.insert(dto);
        return dto.getId();
    }

    // username으로 회원 조회
    public UserDto findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    // id로 회원 조회
    public UserDto findById(Long id) {
        return userMapper.findById(id);
    }

    // 회원 목록
    public List<UserDto> findAll() {
        return userMapper.findAll();
    }

    // 회원 수
    public int count() {
        return userMapper.count();
    }

    // 회원 정보 수정 (아이디 제외, 비밀번호는 입력 시에만 변경)
    @Transactional
    public void update(UserDto dto) {
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            dto.setPassword(passwordEncoder.encode(dto.getPassword()));
        } else {
            dto.setPassword(null);
        }
        userMapper.update(dto);
    }
}
