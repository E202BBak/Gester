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

---

## 이번 변경 사항 정리

### 1) 수정/추가된 파일 목록
아래는 이번 작업에서 수정하거나 새로 추가한 파일과 경로입니다.

#### 수정
- `src/main/java/com/backend/backend/domain/auth/controller/AuthController.java`
- `src/main/java/com/backend/backend/domain/auth/dto/PasswordChangeRequest.java`
- `src/main/java/com/backend/backend/domain/auth/dto/PasswordResetRequest.java`
- `src/main/java/com/backend/backend/domain/auth/service/AuthService.java`
- `src/main/java/com/backend/backend/global/config/SecurityConfig.java`
- `src/main/java/com/backend/backend/global/exception/ErrorCode.java`

#### 추가
- `src/main/java/com/backend/backend/domain/auth/dto/SignupRequest.java`
- `src/main/java/com/backend/backend/domain/auth/dto/CheckEmailRequest.java`
- `src/main/java/com/backend/backend/domain/auth/dto/CheckEmailResponse.java`
- `src/main/java/com/backend/backend/domain/user/controller/UserController.java`
- `src/main/java/com/backend/backend/domain/user/service/UserService.java`
- `src/main/java/com/backend/backend/domain/user/dto/MyProfileResponse.java`

### 2) API 테스트 가이드 (Postman 기준)

#### 2-1. 회원가입 (이메일 인증 포함 흐름)
1) **이메일 인증번호 발송**
```
POST http://localhost:8080/v1/auth/sendcode
Content-Type: application/json

{
  "email": "test@example.com"
}
```

**Response**
```json
{
  "message": "인증번호 발송 성공"
}
```

2) **이메일 인증번호 검증**
```
POST http://localhost:8080/v1/auth/verifycode
Content-Type: application/json

{
  "email": "test@example.com",
  "otp": "1234"
}
```

**Response**
```json
{
  "verificationToken": "VERIFICATION_TOKEN"
}
```

3) **회원가입**
```
POST http://localhost:8080/v1/auth/signup
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "Abcd1234!@",
  "verificationToken": "VERIFICATION_TOKEN"
}
```

**Response**
```json
{
  "message": "회원가입 성공"
}
```

> `verificationToken`은 Redis에 10분 저장되며, 회원가입 성공 시 즉시 삭제됩니다.

#### 2-2. 이메일 중복 체크
```
POST http://localhost:8080/v1/auth/signup/checkemail
Content-Type: application/json

{
  "email": "test@example.com"
}
```

**Response (중복 없음)**
```json
{
  "isDuplicate": false
}
```

**Response (중복 있음)**
```json
{
  "isDuplicate": true
}
```

#### 2-3. 비밀번호 변경 확정 (로그인 상태)
1) **이메일 인증번호 발송**
```
POST http://localhost:8080/v1/auth/sendcode
Content-Type: application/json

{
  "email": "test@example.com"
}
```

2) **이메일 인증번호 검증**
```
POST http://localhost:8080/v1/auth/verifycode
Content-Type: application/json

{
  "email": "test@example.com",
  "otp": "1234"
}
```

3) **비밀번호 변경 확정**
```
POST http://localhost:8080/v1/auth/password/change
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "currentPassword": "OldPass123!@",
  "newPassword": "NewPass123!@",
  "verificationToken": "VERIFICATION_TOKEN"
}
```

**Response**
```json
{
  "message": "비밀번호 변경 성공"
}
```

#### 2-4. 비밀번호 재설정 확정 (비번을 잊은 경우)
1) **이메일 인증번호 발송**
```
POST http://localhost:8080/v1/auth/sendcode
Content-Type: application/json

{
  "email": "test@example.com"
}
```

2) **이메일 인증번호 검증**
```
POST http://localhost:8080/v1/auth/verifycode
Content-Type: application/json

{
  "email": "test@example.com",
  "otp": "1234"
}
```

3) **비밀번호 재설정 확정**
```
POST http://localhost:8080/v1/auth/find/reset
Content-Type: application/json

{
  "email": "test@example.com",
  "newPassword": "NewPass123!@",
  "verificationToken": "VERIFICATION_TOKEN"
}
```

**Response**
```json
{
  "message": "비밀번호 재설정 성공"
}
```

#### 2-5. 내 정보 조회
```
GET http://localhost:8080/v1/users/check
Authorization: Bearer {accessToken}
```

**Response**
```json
{
  "email": "test@example.com"
}
```

### 3) 구현 방식 요약
- **회원가입/비밀번호 변경/비밀번호 재설정**은 `/v1/auth/verifycode`에서 받은 `verificationToken`을 Redis(`auth:verification-token:{email}`)에 저장한 값을 비교해 검증합니다.
- 검증 성공 시 Redis에 저장된 토큰을 즉시 삭제하여 재사용이 불가능하도록 처리했습니다.
- **이메일 중복 체크**는 `accounts` 테이블에서 동일 이메일 존재 여부를 확인해 `isDuplicate` 응답을 반환합니다.
- **내 정보 조회**는 JWT의 `accountId`(subject)로 계정을 조회하고 이메일만 응답합니다.
=======
