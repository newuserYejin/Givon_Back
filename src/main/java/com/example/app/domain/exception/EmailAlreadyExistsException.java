package com.example.app.domain.exception;

// 이미 사용 중인 이메일에 대해 발생하는 예외이다.
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("Email already exists: " + email);
    }
}
