package com.example.app.service;

import org.springframework.security.core.Authentication;

import com.example.app.dto.auth.AuthLoginRequest;
import com.example.app.dto.auth.AuthLoginResponse;
import com.example.app.dto.auth.AuthSignupRequest;
import com.example.app.dto.auth.AuthUserResponse;

// 인증 관련 비즈니스 로직을 제공하는 서비스 계약이다.
public interface AuthService {

    // 회원가입을 처리한다.
    AuthUserResponse signup(AuthSignupRequest request);

    // 로그인을 처리하고 JWT를 발급한다.
    AuthLoginResponse login(AuthLoginRequest request);

    // 현재 인증된 사용자의 정보를 반환한다.
    AuthUserResponse me(Authentication authentication);
}
