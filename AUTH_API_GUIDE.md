# 인증 API 가이드

이 문서는 프론트엔드와 백엔드를 연결할 때 필요한 인증 API 사용법을 정리한 문서입니다.

## 기본 정보

- Base URL: `http://localhost:8080`
- 인증 방식: `JWT Bearer Token`
- 세션 사용: 없음
- 공통 응답 형식:

```json
{
  "success": true,
  "data": {},
  "message": ""
}
```

## 로그인에 사용할 테스트 계정

아래 계정은 DB에 테스트 데이터를 넣었을 때 사용할 수 있는 로그인 정보입니다.

- 기부자 계정
  - 이메일: `donor@example.com`
  - 비밀번호: `Donor123!`
  - 역할: `DONOR`

- 기관 관리자 계정
  - 이메일: `org@example.com`
  - 비밀번호: `Org123!`
  - 역할: `ORGANIZATION`

- 플랫폼 관리자 계정
  - 이메일: `admin@example.com`
  - 비밀번호: `Admin123!`
  - 역할: `ADMIN`

## 인증 흐름

1. `POST /api/auth/signup`으로 회원가입
2. `POST /api/auth/login`으로 로그인
3. 응답의 `accessToken`을 프론트에서 저장
4. 이후 요청마다 헤더에 `Authorization: Bearer {accessToken}` 추가
5. `GET /api/auth/me`로 현재 로그인 사용자 정보 확인

## 회원가입

`POST /api/auth/signup`

### Request

```json
{
  "name": "홍길동",
  "email": "donor@example.com",
  "password": "Donor123!"
}
```

### Response

```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "홍길동",
    "email": "donor@example.com",
    "role": "DONOR"
  },
  "message": "Signup successful"
}
```

### 비고

- 가입 시 비밀번호는 서버에서 `BCryptPasswordEncoder`로 암호화됩니다.
- 기본 역할은 `DONOR`입니다.

## 로그인

`POST /api/auth/login`

### Request

```json
{
  "email": "donor@example.com",
  "password": "Donor123!"
}
```

### Response

```json
{
  "success": true,
  "data": {
    "tokenType": "Bearer",
    "accessToken": "eyJhbGciOiJIUzI1NiJ9....",
    "user": {
      "id": 1,
      "name": "홍길동",
      "email": "donor@example.com",
      "role": "DONOR"
    }
  },
  "message": "Login successful"
}
```

### 비고

- 로그인 성공 시 JWT 토큰이 발급됩니다.
- 프론트에서는 `accessToken`만 저장해도 됩니다.

## 내 정보 조회

`GET /api/auth/me`

### Header

```http
Authorization: Bearer {accessToken}
```

### Response

```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "홍길동",
    "email": "donor@example.com",
    "role": "DONOR"
  },
  "message": "Current user fetched"
}
```

### 비고

- 토큰이 없거나 만료되면 `401 Unauthorized`가 반환됩니다.
- 토큰은 `Bearer` 형식으로 전달해야 합니다.

## 프론트 연동 예시

### 로그인 후 토큰 저장

```javascript
const response = await fetch("http://localhost:8080/api/auth/login", {
  method: "POST",
  headers: {
    "Content-Type": "application/json",
  },
  body: JSON.stringify({
    email: "donor@example.com",
    password: "Donor123!",
  }),
});

const result = await response.json();
localStorage.setItem("accessToken", result.data.accessToken);
```

### 인증이 필요한 요청

```javascript
const token = localStorage.getItem("accessToken");

const response = await fetch("http://localhost:8080/api/auth/me", {
  headers: {
    Authorization: `Bearer ${token}`,
  },
});

const result = await response.json();
```

## 에러 응답 예시

```json
{
  "success": false,
  "data": null,
  "message": "Invalid email or password"
}
```

## 역할 값

- `DONOR`
- `ORGANIZATION`
- `ADMIN`

## 참고

- CORS는 `http://localhost:3000`과 `http://localhost:5173`을 허용합니다.
- 서버 포트는 `8080`입니다.
