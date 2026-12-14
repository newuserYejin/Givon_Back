package com.example.app.dto;

// 홈 목록에 공개할 기관 정보만 담는다.
public record OrganizationSummaryResponse(String id, String name, String category, String description) {
}
