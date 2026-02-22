# Google 로그인 설정 방법

## 1. Google Cloud Console에서 OAuth 클라이언트 만들기

1. **Google Cloud Console** 접속: https://console.cloud.google.com/
2. 프로젝트 선택 또는 새 프로젝트 생성
3. 왼쪽 메뉴 **API 및 서비스** → **사용자 인증 정보**
4. **+ 사용자 인증 정보 만들기** → **OAuth 클라이언트 ID**
5. **애플리케이션 유형**: "웹 애플리케이션" 선택
6. **이름**: 예) "급구 웹"
7. **승인된 리디렉션 URI**에 아래 주소 추가 (실제 포트/도메인에 맞게 수정):
   - 로컬: `http://localhost:8090/login/oauth2/code/google`
   - 운영: `https://your-domain.com/login/oauth2/code/google`
8. **만들기** 클릭 후 **클라이언트 ID**와 **클라이언트 보안 비밀** 복사

## 2. application.properties에 넣기

`src/main/resources/application.properties`에서 다음 값을 **실제 발급받은 값**으로 교체:

```properties
spring.security.oauth2.client.registration.google.client-id=발급받은_클라이언트_ID
spring.security.oauth2.client.registration.google.client-secret=발급받은_클라이언트_보안_비밀
```

- **주의**: `client-secret`은 외부에 노출되지 않도록 운영 환경에서는 환경 변수나 시크릿 관리 사용 권장

## 3. 동작 확인

1. 애플리케이션 재시작
2. 로그인 페이지에서 **Google로 로그인** 클릭
3. Google 계정 선택 후 로그인되면 메인(/)으로 이동

## 4. (선택) 로그인 후 사용자 정보 활용

Google 로그인 후 서버에서 이메일·이름 등을 쓰려면 `Authentication` 또는 `@AuthenticationPrincipal OAuth2User`로 받아서 사용할 수 있습니다.  
DB에 “이메일 기준 첫 로그인 시 자동 가입” 등 연동은 서비스/컨트롤러에서 구현하면 됩니다.
