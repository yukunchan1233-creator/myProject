package com.blog.service;		// 언제호출?  :  로그인폼에서  Post /login  => UsernamePasswordAuthenticationFilter가 가로챔 => 아이디,비번을 꺼냄 => AuthenticationManager에게 이계정 맞아? 요청

import com.blog.domain.UserDto;
import com.blog.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service		// 스프링이 이 클래스를 빈(Bean) 으로 등록하게 함.
@RequiredArgsConstructor  //final 필드만 모아서 생성자 자동 생성.
public class CustomUserDetailsService implements UserDetailsService {

	    private final UserMapper userMapper;
	
	    @Override
	    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		        
	    		UserDto user = userMapper.findByUsername(username);		//DB에서 사용자 찾기
		        if (user == null) {		//사용자 없는 경우 예외
		            throw new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + username);
		        }
		
		        String role = "ROLE_" + user.getRoleType();
		        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
		                new SimpleGrantedAuthority(role)
		        );
		
		        return User.builder()
		                .username(user.getUsername())
		                .password(user.getPassword())		// DB에 저장된 암호화된 비밀번호
		                .authorities(authorities)
		                .disabled(!Boolean.TRUE.equals(user.getEnabled()))
		                .build();
	    }
}
