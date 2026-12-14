package com.example.app.service.impl;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.app.domain.User;
import com.example.app.domain.UserRole;
import com.example.app.domain.exception.EmailAlreadyExistsException;
import com.example.app.domain.exception.InvalidCredentialsException;
import com.example.app.dto.auth.AuthLoginRequest;
import com.example.app.dto.auth.AuthLoginResponse;
import com.example.app.dto.auth.AuthSignupRequest;
import com.example.app.dto.auth.AuthUserResponse;
import com.example.app.mapper.UserMapper;
import com.example.app.security.CustomUserDetails;
import com.example.app.security.JwtTokenProvider;
import com.example.app.service.AuthService;

// 회원가입, 로그인, 내 정보 조회를 처리하는 서비스 구현체이다.
@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider
    ) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    // 회원가입을 처리한다.
    @Override
    @Transactional
    public AuthUserResponse signup(AuthSignupRequest request) {
        String email = request.getEmail().trim();
        if (userMapper.findByEmail(email) != null) {
            throw new EmailAlreadyExistsException(email);
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.DONOR.name());

        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException ex) {
            throw new EmailAlreadyExistsException(email);
        }
        return toAuthUserResponse(user);
    }

    // 로그인을 처리하고 JWT를 발급한다.
    @Override
    @Transactional(readOnly = true)
    public AuthLoginResponse login(AuthLoginRequest request) {
        Authentication authentication;

        try {
            authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (BadCredentialsException ex) {
            throw new InvalidCredentialsException();
        }

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtTokenProvider.createToken(principal);
        return new AuthLoginResponse("Bearer", token, toAuthUserResponse(principal));
    }

    // 현재 인증된 사용자의 정보를 반환한다.
    @Override
    @Transactional(readOnly = true)
    public AuthUserResponse me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new InvalidCredentialsException();
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails customUserDetails) {
            return new AuthUserResponse(
                    customUserDetails.getId(),
                    customUserDetails.getName(),
                    customUserDetails.getUsername(),
                    customUserDetails.getRole()
            );
        }
        throw new InvalidCredentialsException();
    }

    // 도메인 객체를 인증 응답 DTO로 변환한다.
    private AuthUserResponse toAuthUserResponse(User user) {
        return new AuthUserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    // 인증 사용자 상세 정보를 응답 DTO로 변환한다.
    private AuthUserResponse toAuthUserResponse(CustomUserDetails user) {
        return new AuthUserResponse(user.getId(), user.getName(), user.getUsername(), user.getRole());
    }
}
