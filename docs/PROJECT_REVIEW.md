# 급구(당일알바) 프로젝트 점검 보고서

프로젝트 전체를 읽고 **부족한 부분**, **우려해야 할 부분**, **추가하면 좋을 부분**을 정리했습니다.

---

## 1. 우려해야 할 부분 (보안·안정성)

### 1.1 관리자 페이지 접근 제한 없음 (치명적)
- **현상**: `SecurityConfig`에서 `/admin`, `/admin/**`가 `permitAll()`로 열려 있음. 로그인하지 않은 사용자도 `/admin` 접근 가능.
- **위험**: 회원 목록, 댓글 삭제, 대시보드 등 관리 기능이 누구나 사용 가능.
- **조치**: `requestMatchers("/admin", "/admin/**").hasRole("ADMIN")` 추가 후, 나머지 인증 필요 경로는 `.authenticated()` 등으로 정리.

### 1.2 회원가입 시 roleType 조작 가능
- **현상**: `AuthController.register()`에서 `@RequestParam("roleType")`을 그대로 DB에 저장. 클라이언트가 `roleType=ADMIN`으로 요청하면 관리자 계정 생성 가능.
- **조치**: 서버에서 `roleType`을 **WORKER**, **EMPLOYER**만 허용하도록 화이트리스트 검증. 그 외 값이면 400 또는 기본값(WORKER) 처리.

### 1.3 마이페이지·로그인 후 경로 보호 부족
- **현상**: `/mypage`, `/mypage/**`도 `permitAll()`에 포함. 컨트롤러에서만 `auth == null` 체크 후 리다이렉트.
- **위험**: 보안 정책이 한 곳(SecurityConfig)에 모여 있지 않아, 새 URL 추가 시 누락 가능.
- **조치**: `/mypage`, `/mypage/**`는 `.authenticated()`로 두고, 인증 필요 경로를 SecurityConfig에 명시.

### 1.4 DB 비밀번호 평문 노출
- **현상**: `application.properties`에 `spring.datasource.password=1234` 등이 그대로 있음.
- **조치**: 운영 환경에서는 환경 변수(`SPRING_DATASOURCE_PASSWORD`) 또는 시크릿 관리 사용. `application-prod.yml` 분리 후 `spring.profiles.active=prod` 등으로 전환.

### 1.5 공고 등록 시 필수값 미검증
- **현상**: `JobController.register()`에서 `workStartDate`, `workEndDate` 등이 빈 문자열이면 `parseDate()`가 `null` 반환. 스키마는 `work_start_date`, `work_end_date` NOT NULL.
- **위험**: 날짜 없이 등록 요청 시 DB 예외 발생.
- **조치**: 서비스 또는 컨트롤러에서 필수 항목(제목, 근무 시작/종료일, 시간, wageType 등) 검증 후 400 + 메시지 반환.

### 1.6 OAuth 설정 placeholder
- **현상**: `application.properties`에 `YOUR_GOOGLE_CLIENT_ID` 등이 그대로 있으면 Google 로그인 실패.
- **조치**: 실제 사용 시 Client ID/Secret 발급 후 설정. 미사용 시 `spring.security.oauth2.client.registration.google` 비활성화 또는 로그인 화면에서 Google 버튼 숨김 처리.

---

## 2. 부족한 부분

### 2.1 입력값 검증(Bean Validation) 없음
- **현상**: 회원가입, 개인정보 수정, 공고 등록, 커뮤니티 글쓰기 등에서 `@Valid` + `@NotBlank`, `@Size`, `@Email` 등 미사용.
- **영향**: 빈 문자열, 너무 긴 값, 잘못된 이메일 형식이 그대로 DB/서비스로 전달될 수 있음.
- **추가 권장**:  
  - `UserDto`, `JobPostDto` 등에 `@NotBlank`, `@Size`, `@Email` 적용  
  - 컨트롤러에서 `@Valid` 및 `BindingResult`로 에러 메시지 반환

### 2.2 전역 예외 처리 없음
- **현상**: `@ControllerAdvice` + `@ExceptionHandler` 없음. 서비스/매퍼에서 발생한 예외가 그대로 Whitelabel Error 등으로 노출될 수 있음.
- **추가 권장**:  
  - `IllegalArgumentException` → 400 + 메시지  
  - `UsernameNotFoundException` 등 인증 예외 → 로그인 페이지 리다이렉트 또는 401  
  - 기타 예외 → 공통 에러 페이지 또는 JSON 에러 메시지

### 2.3 로깅 부족
- **현상**: 컨트롤러/서비스에 로그인 실패, 공고 지원, 회원가입, 관리자 삭제 등에 대한 로그가 거의 없음.
- **추가 권장**:  
  - 로그인 성공/실패, 역할  
  - 공고 등록/지원  
  - 관리자 기능(댓글 삭제 등)  
  - `log.info` / `log.warn` / `log.error`로 요청 식별 가능한 수준으로 기록

### 2.4 회원가입 시 이력서·첨부파일 미저장
- **현상**: `auth/register.html`에 이력서 파일(`resumeFile`), 온라인 이력서 항목이 있으나 `AuthController.register()`는 `MultipartFile`을 받지 않음. `user_file` 테이블도 사용처 없음.
- **추가 권장**:  
  - 이력서를 실제로 쓸 경우: `MultipartFile` 수신 → 검증(크기, 확장자) → `file.upload.path`에 저장 후 `user_file`에 경로 저장  
  - 사용하지 않을 경우: 폼에서 파일/온라인 이력서 블록 제거하여 UI와 동작 일치

### 2.5 목록 조회 페이징 없음
- **현상**: 공고 목록(`/jobs`), 지원 목록, 근무이력, 블로그 목록, 커뮤니티 목록, 관리자 회원/댓글 목록이 전부 한 번에 조회.
- **영향**: 데이터가 많아지면 응답 지연, 메모리 사용 증가.
- **추가 권장**:  
  - MyBatis `LIMIT #{offset}, #{size}` 또는 PageHelper  
  - Spring Data `Pageable` 도입 시 컨트롤러에서 `Page` 반환, 화면에 페이지네이션 UI 추가

### 2.6 공고 수정·삭제 기능 없음
- **현상**: 공고 등록만 있고, 수정/삭제(또는 마감 처리) API/화면이 없음.
- **추가 권장**:  
  - 본인 공고만 수정/삭제 가능하도록 `job_post.user_id`와 로그인 사용자 비교  
  - `status`를 'CLOSED', 'DELETED' 등으로 두고 목록/상세에서 제외하는 방식도 가능

### 2.7 채용자용 "지원자 목록" 없음
- **현상**: 구직자는 지원 목록/근무이력을 보지만, 채용자는 "내 공고에 누가 지원했는지" 보는 화면이 없음.
- **추가 권장**:  
  - 마이페이지 또는 공고 상세에서 "지원자 목록" (채용자만)  
  - `job_application` + `user` JOIN으로 지원자 이름, 연락처 등 표시 (개인정보 노출 범위는 정책에 맞게)

### 2.8 사용하지 않는 코드
- **현상**: `MockDataUtil.java`가 어디에서도 import/사용되지 않음. DB 연동 후 남은 코드로 보임.
- **조치**: 사용 계획이 없으면 삭제하여 유지보수 부담 감소.

---

## 3. 추가하면 좋은 부분

### 3.1 비밀번호 정책
- **추가 권장**:  
  - 최소 길이(예: 8자), 영문/숫자/특수문자 조합 등 규칙을 `UserService.register()` 또는 Validator에서 검증  
  - 메시지 프로퍼티에 "비밀번호는 8자 이상이어야 합니다" 등 메시지 추가

### 3.2 아이디/이메일 중복 체크 API
- **추가 권장**: 회원가입 폼에서 실시간으로 아이디/이메일 중복 여부 확인 (GET 또는 POST `/register/check-username`, `/check-email`). 중복 시 가입 버튼 비활성화 또는 메시지 표시.

### 3.3 공고 마감일/노출 기간 반영
- **현상**: 스키마에 `posting_start_date`, `posting_end_date`가 있으나, `findByCondition` 등에서는 `status = 'ACTIVE'`만 사용. 기간이 지난 공고도 노출될 수 있음.
- **추가 권장**:  
  - `AND jp.posting_end_date >= CURDATE()` (또는 `>= #{today}`) 조건 추가  
  - 또는 배치/스케줄러로 기간 지난 공고의 `status`를 'CLOSED'로 변경

### 3.4 “오늘 가입” 통계 구현
- **현상**: `AdminHomeController`에서 `todayMembers`를 0으로 하드코딩.
- **추가 권장**: `UserMapper`에 `countByCreatedAtAfter(LocalDate today)` 등 추가 후, `created_at >= 오늘 00:00:00` 조건으로 집계.

### 3.5 에러/성공 메시지 일원화
- **현상**: 일부는 `ra.addFlashAttribute("message", "mypage.updated")`처럼 메시지 키를 쓰고, 일부는 `"가입이 완료되었습니다."`처럼 한글 문자열을 직접 넣음.
- **추가 권장**: 가능한 한 `messages.properties` 키만 사용하고, Thymeleaf에서 `th:text="#{${message}}"`로 통일. 다국어 대응도 유지하기 쉬움.

### 3.6 CSRF 토큰
- **현상**: SecurityConfig에 `http.csrf(csrf -> {})`만 있고, CSRF 비활성화인지 설정만 하고 끝인 것처럼 보임. Thymeleaf 폼은 기본적으로 `_csrf`를 넣어 주므로, CSRF를 켜 두는 편이 안전함.
- **추가 권장**: CSRF를 명시적으로 활성화(기본값 유지)하고, 모든 POST 폼에 `th:action`으로 동일 도메인 요청이 나가도록 유지.

### 3.7 Health/Actuator (운영 환경)
- **추가 권장**: `spring-boot-starter-actuator` 추가 후 `/actuator/health`만 노출. DB 연결 상태 등 간단한 헬스 체크용. 보안 설정으로 actuator 경로는 내부망에서만 접근하도록 제한.

### 3.8 테스트
- **현상**: 서비스/컨트롤러 단위 테스트, 통합 테스트가 보이지 않음.
- **추가 권장**:  
  - `UserService.register()` (중복 아이디, 비밀번호 암호화)  
  - `JobPostService.apply()` (중복 지원 방지)  
  - `AuthController` roleType 검증(추가 후)  
  - Spring Security Test로 `/admin`은 ADMIN만 접근 가능한지 검증

---

## 4. 정리 표

| 구분 | 항목 | 심각도 | 권장 조치 |
|------|------|--------|-----------|
| 보안 | 관리자 URL permitAll | 높음 | hasRole("ADMIN") 적용 |
| 보안 | roleType 서버 검증 없음 | 높음 | WORKER/EMPLOYER만 허용 |
| 보안 | 마이페이지 URL permitAll | 중간 | authenticated() 적용 |
| 안정성 | 공고 등록 필수값 미검증 | 중간 | 서버 검증 + 400 처리 |
| 기능 | 페이징 없음 | 중간 | 목록 API/화면에 페이징 |
| 기능 | 공고 수정/삭제 없음 | 중간 | 본인 공고 수정/삭제 API·화면 |
| 기능 | 채용자 지원자 목록 없음 | 낮음 | 마이페이지에 지원자 목록 |
| 유지보수 | MockDataUtil 미사용 | 낮음 | 삭제 |
| 개선 | Bean Validation | 권장 | DTO + @Valid 도입 |
| 개선 | 전역 예외 처리 | 권장 | @ControllerAdvice |
| 개선 | 로깅 | 권장 | 주요 기능에 로그 |
| 개선 | 이력서 파일 저장 or UI 정리 | 권장 | 구현 또는 폼 단순화 |

---

## 5. 데이터(채용자/구직자 1명씩) 관련

- 스키마(`docs/schema.sql`)와 엔티티/DTO가 잘 맞고, `user` → `job_post` → `job_application` 관계도 일관됩니다.
- 채용자 1명, 구직자 1명 넣었다면:  
  - 채용자로 로그인 → 공고 등록 → `/jobs`에서 해당 공고 노출  
  - 구직자로 로그인 → 공고 상세에서 지원 → 마이페이지 지원목록/근무이력에 반영  
  이 흐름은 현재 코드만으로도 동작 가능합니다.
- 다만 위 1.1(관리자 접근 제한), 1.2(roleType 검증), 1.5(공고 필수값 검증)를 먼저 적용하면, 테스트 데이터를 넣고 흐름을 확인할 때 더 안전합니다.

원하면 위 항목 중에서 “지금 바로 코드로 반영할 부분”을 골라서 패치 예시(컨트롤러/설정/서비스 수정안)까지 작성해 줄 수 있습니다.
