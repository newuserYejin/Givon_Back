package com.example.app.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.app.dto.ApiResponse;
import com.example.app.dto.auth.AuthLoginRequest;
import com.example.app.dto.auth.AuthLoginResponse;
import com.example.app.dto.auth.AuthSignupRequest;
import com.example.app.dto.auth.AuthUserResponse;
import com.example.app.service.AuthService;

import jakarta.validation.Valid;

// 로그인과 회원가입, 현재 사용자 조회를 담당하는 컨트롤러이다.
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // 회원가입을 처리한다.
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<AuthUserResponse>> signup(@Valid @RequestBody AuthSignupRequest request) {
        AuthUserResponse data = authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(data, "Signup successful"));
    }

    // 로그인을 처리하고 JWT를 발급한다.
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthLoginResponse>> login(@Valid @RequestBody AuthLoginRequest request) {
        AuthLoginResponse data = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(data, "Login successful"));
    }

    // 현재 인증된 사용자의 정보를 반환한다.
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AuthUserResponse>> me(Authentication authentication) {
        AuthUserResponse data = authService.me(authentication);
        return ResponseEntity.ok(ApiResponse.success(data, "Current user fetched"));
    }
}
