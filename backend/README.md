# Backend (Spring Boot)

## Email OTP API (통합)

### 1) 추가로 기입해야 하는 값 & 위치
아래 설정은 `src/main/resources/application.yaml`에 기입합니다.

```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: "YOUR_GMAIL_ADDRESS"        # 실제 Gmail 주소
    password: "YOUR_GMAIL_APP_PASSWORD"   # Gmail 앱 비밀번호

app:
  auth:
    mail:
      from: "YOUR_GMAIL_ADDRESS"          # 발신자 주소 (일반적으로 username과 동일)
```

> Gmail 앱 비밀번호는 Google 계정 > 보안 > 앱 비밀번호 메뉴에서 생성할 수 있습니다.

기본 OTP 정책(4자리, 3분 만료, verificationToken 10분)은 `application.yaml`에 이미 기본값으로 들어가 있으며 필요 시 조정 가능합니다.

```yaml
app:
  auth:
    otp:
      length: 4
      expire: 3m
      verification-token-expire: 10m
```

### 2) 로컬 Redis 실행 (docker compose)
루트 디렉터리(`/workspace/test02`)에서 아래 명령어로 바로 실행할 수 있습니다.

```bash
docker compose up -d
```

기본 포트 `6379`로 `redis`가 올라옵니다.

### 3) Postman 테스트 가이드

#### 3-1. 인증번호(OTP 4자리) 이메일 발송
**Request**
```
POST http://localhost:8080/v1/auth/sendcode
Content-Type: application/json

{
  "email": "test@example.com"
}
```

**Response (200 OK)**
```json
{
  "message": "인증번호 발송 성공"
}
```

#### 3-2. 인증번호(OTP) 검증
**Request**
```
POST http://localhost:8080/v1/auth/verifycode
Content-Type: application/json

{
  "email": "test@example.com",
  "otp": "1234"
}
```

**Response (200 OK)**
```json
{
  "verificationToken": "VERIFICATION_TOKEN"
}
```

> `verificationToken`은 Redis에 최대 10분 저장되며, 사용 후 즉시 삭제되는 것을 전제로 합니다.
