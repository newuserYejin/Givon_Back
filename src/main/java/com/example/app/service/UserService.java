package com.example.app.service;

import com.example.app.dto.UserCreateRequest;
import com.example.app.dto.UserResponse;
import com.example.app.dto.UserResponseDto;
import com.example.app.dto.UserUpdateRequest;

import java.util.List;

// 사용자 비즈니스 로직을 제공하는 서비스 계약이다.
public interface UserService {

    // 사용자 목록을 조회한다.
    List<UserResponseDto> getUsers();

    // 단일 사용자를 조회한다.
    UserResponse getUser(Long id);

    // 사용자를 등록한다.
    UserResponse createUser(UserCreateRequest request);

    // 사용자를 수정한다.
    UserResponse updateUser(Long id, UserUpdateRequest request);

    // 사용자를 삭제한다.
    void deleteUser(Long id);
}
