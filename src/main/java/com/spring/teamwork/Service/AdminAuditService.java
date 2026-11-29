package com.spring.teamwork.Service;

/** 管理员操作审计日志 */
public interface AdminAuditService {

    void log(Long adminId, String action, String targetType, Long targetId, String detail);
}
