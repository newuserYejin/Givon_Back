package com.example.app.dto.auth;

// 인증 사용자 정보를 담는 응답 DTO이다.
public record AuthUserResponse(Long id, String name, String email, String role) {
}
