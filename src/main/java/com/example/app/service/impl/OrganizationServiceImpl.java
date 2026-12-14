package com.example.app.service.impl;

import java.util.List;

import com.example.app.dto.OrganizationSummaryResponse;
import com.example.app.mapper.OrganizationMapper;
import com.example.app.service.OrganizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 홈에 공개할 활성 기관을 읽기 전용으로 조회한다.
@Service
public class OrganizationServiceImpl implements OrganizationService {

    private final OrganizationMapper organizationMapper;

    public OrganizationServiceImpl(OrganizationMapper organizationMapper) {
        this.organizationMapper = organizationMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrganizationSummaryResponse> getActiveOrganizations() {
        return organizationMapper.findActiveOrganizations();
    }
}
