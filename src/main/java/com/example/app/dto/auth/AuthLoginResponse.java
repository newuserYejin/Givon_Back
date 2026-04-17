package com.example.app.dto.auth;

// 로그인 성공 응답 DTO이다.
public record AuthLoginResponse(String tokenType, String accessToken, AuthUserResponse user) {
}
