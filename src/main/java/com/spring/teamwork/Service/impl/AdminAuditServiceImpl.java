package com.spring.teamwork.Service.impl;

import com.spring.teamwork.Mapper.AdminAuditLogMapper;
import com.spring.teamwork.Service.AdminAuditService;
import com.spring.teamwork.model.Entity.AdminAuditLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminAuditServiceImpl implements AdminAuditService {

    private final AdminAuditLogMapper adminAuditLogMapper;

    @Override
    public void log(Long adminId, String action, String targetType, Long targetId, String detail) {
        AdminAuditLog logEntry = new AdminAuditLog();
        logEntry.setAdminId(adminId);
        logEntry.setAction(action);
        logEntry.setTargetType(targetType);
        logEntry.setTargetId(targetId);
        logEntry.setDetail(detail);
        logEntry.setCreatedAt(LocalDateTime.now());
        adminAuditLogMapper.insert(logEntry);
    }
}
