package com.example.app.domain.exception;

// 로그인 자격 증명이 유효하지 않을 때 발생하는 예외이다.
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
