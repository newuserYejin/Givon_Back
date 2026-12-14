package com.example.app.controller;

import java.util.List;

import com.example.app.dto.OrganizationSummaryResponse;
import com.example.app.service.OrganizationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 홈에 표시할 공개 기관 목록을 제공한다.
@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    // 활성 기관의 공개 정보를 반환한다.
    @GetMapping
    public List<OrganizationSummaryResponse> getOrganizations() {
        return organizationService.getActiveOrganizations();
    }
}
