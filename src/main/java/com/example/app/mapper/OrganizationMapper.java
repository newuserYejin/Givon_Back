package com.example.app.mapper;

import java.util.List;

import com.example.app.dto.OrganizationSummaryResponse;

// 기관 목록 조회 SQL과 공개 응답을 연결한다.
public interface OrganizationMapper {

    List<OrganizationSummaryResponse> findActiveOrganizations();
}
