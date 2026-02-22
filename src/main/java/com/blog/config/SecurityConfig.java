package com.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.blog.service.CustomUserDetailsService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private final CustomUserDetailsService customUserDetailsService;

	public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
		this.customUserDetailsService = customUserDetailsService;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> {})  // CSRF 활성화 (Thymeleaf th:action이 자동 포함)
			.authorizeHttpRequests(a -> a
				.requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
				.requestMatchers("/mypage", "/mypage/**").authenticated()
				.requestMatchers("/jobs/register", "/jobs/register/**").hasAnyRole("EMPLOYER", "ADMIN")
				.requestMatchers(HttpMethod.POST, "/jobs/*/apply").hasAnyRole("WORKER", "ADMIN")
				.requestMatchers("/community", "/community/**").authenticated()
				.requestMatchers(
								"/",
								"/login",
								"/register",
								"/error",
								"/jobs",
								"/jobs/**",
								"/blog",
								"/blog/**",
								"/css/**",
								"/js/**",
								"/images/**",
								"/files/**"
				).permitAll()
				.anyRequest().authenticated()
			)
			.formLogin(f -> f        // 폼 로그인 관련 규칙을 빌더에 추가하기

					        // [1] 로그인 안 한 사용자가 보호된 URL 접근 → 여기로 리다이렉트 (GET /login)
					        .loginPage("/login")   // /login을 GET으로 열면 너가 만든 로그인 페이지가 나와야 해.
    												// 이건 “로그인 처리”가 아니라 “로그인 화면 보여주기” 경로.
					        						
					        // [2] 로그인 페이지/로그인 처리 URL은 인증 없이 접근 허용(로그인 루프 방지)
					        .permitAll()
		
					        // [3] 로그인 폼 제출(POST /login) 들어오면 Security가 처리(컨트롤러가 아님)
					        .loginProcessingUrl("/login")   
					             /* “로그인 처리(인증 시도) 를 이 주소로 받겠다”
					         	form태그로 Post/login이 들어오면 UsernamePasswordAuthenticationFilter가 먼저 가로챔
						         => 요청 파라미터에서 username/password꺼내서
						         => AuthenticationManager에게 계정인증시킴
						         => 결과에따라 성공/실패 로직 받기
						         (핵심: 이 URL은 컨트롤러가 처리하지 않는다. Spring Security필터가 처리한다.)
						         loginPage도 /login, processingUrl도 /login 이렇게 같아도 됨.
						         GET /login → 화면
						         POST /login → 처리
						         (근데 폼이 POST가 아니라 GET이면 로그인 처리 자체가 안 됨.) */
		
					        // [4] 필터가 읽을 파라미터 이름 지정
					        .usernameParameter("username")
					        .passwordParameter("password")
		
					        // [5] 인증 결과(성공/실패) 처리 - 강사님 방식: 로그인 성공 시 항상 "/" 로 이동
					        .defaultSuccessUrl("/", true) 
					        /* successHandler vs defaultSuccessUrl
					           defaultSuccessUrl("/home") → “성공하면 여기로 보내줘” 단순 룰
					           successHandler(...) → “성공하면 내가 코드를 실행할게. redirect도 내가 결정할게”
					           ✅ 결론:
					           단순히 특정 페이지로 보내기만 하면 → defaultSuccessUrl()이 더 깔끔함
					           조건 분기/로깅/복귀URL/세션처리/JSON응답 등 커스텀이 필요하면 → successHandler()가 맞음 */
					        .failureUrl("/login?error=true")
			)		
			// OAuth2 Google 사용 시 application에 client-id/secret 등록 후 아래 블록 복구
			// .oauth2Login(oauth2 -> oauth2.loginPage("/login").successHandler(loginSuccessHandler()).failureUrl("/login?error=true"))
			.logout(o -> o
							.logoutUrl("/logout")
							.logoutSuccessUrl("/login?logout=true")
							.invalidateHttpSession(true)
							.deleteCookies("JSESSIONID")
							.permitAll()
			)
			.userDetailsService(customUserDetailsService);
		return http.build();			//http.build()에서 설정이 SecurityFilterChain(필터 묶음) 으로 확정됨
	}
}
