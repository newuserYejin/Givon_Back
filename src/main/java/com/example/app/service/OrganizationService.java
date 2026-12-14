package com.example.app.service;

import java.util.List;

import com.example.app.dto.OrganizationSummaryResponse;

// 공개 기관 목록의 조회 계약이다.
public interface OrganizationService {

    List<OrganizationSummaryResponse> getActiveOrganizations();
}
