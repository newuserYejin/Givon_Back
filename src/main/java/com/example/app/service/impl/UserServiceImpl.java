package com.example.app.service.impl;

import com.example.app.domain.User;
import com.example.app.domain.exception.EmailAlreadyExistsException;
import com.example.app.domain.exception.UserNotFoundException;
import com.example.app.dto.UserCreateRequest;
import com.example.app.dto.UserResponse;
import com.example.app.dto.UserResponseDto;
import com.example.app.dto.UserUpdateRequest;
import com.example.app.mapper.UserMapper;
import com.example.app.service.UserService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// 사용자 조회 및 변경 로직을 처리하는 서비스 구현체이다.
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    // 사용자 목록을 조회한다.
    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> getUsers() {
        return userMapper.findAll()
                .stream()
                .map(this::toListResponse)
                .toList();
    }

    // 단일 사용자를 조회한다.
    @Override
    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        return toResponse(findExistingUser(id));
    }

    // 사용자를 등록한다.
    @Override
    @Transactional
    public UserResponse createUser(UserCreateRequest request) {
        LocalDateTime now = LocalDateTime.now();

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole("DONOR");
        user.setPhone(request.getPhone());
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        userMapper.insert(user);
        return toResponse(user);
    }

    // 사용자를 수정한다.
    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = findExistingUser(id);
        String email = request.getEmail().trim();
        user.setName(request.getName());
        user.setEmail(email);
        user.setPhone(request.getPhone());
        user.setUpdatedAt(LocalDateTime.now());

        try {
            userMapper.update(user);
        } catch (DuplicateKeyException ex) {
            throw new EmailAlreadyExistsException(email);
        }
        return toResponse(user);
    }

    // 사용자를 삭제한다.
    @Override
    @Transactional
    public void deleteUser(Long id) {
        int deleted = userMapper.deleteById(id);
        if (deleted == 0) {
            throw new UserNotFoundException(id);
        }
    }

    // 기존 사용자를 조회하고 없으면 예외를 발생시킨다.
    private User findExistingUser(Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            throw new UserNotFoundException(id);
        }
        return user;
    }

    // 조회 API에서 사용할 응답 DTO로 변환한다.
    private UserResponseDto toListResponse(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }

    // 기존 단건 응답 DTO로 변환한다.
    private UserResponse toResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setPhone(user.getPhone());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;
    }
}
