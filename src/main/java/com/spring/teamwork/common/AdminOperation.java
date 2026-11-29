package com.spring.teamwork.common;

/**
 * 管理员操作审计日志的 action 常量（字符串，避免枚举膨胀）。
 */
public final class AdminOperation {
    public static final String BAN_USER = "BAN_USER";
    public static final String UNBAN_USER = "UNBAN_USER";
    public static final String PROMOTE_ADMIN = "PROMOTE_ADMIN";
    public static final String DEMOTE_ADMIN = "DEMOTE_ADMIN";
    public static final String AUDIT_CONTENT = "AUDIT_CONTENT";
    public static final String AUDIT_FAKE_PROOF = "AUDIT_FAKE_PROOF";
    public static final String DISPUTE_HANDLE = "DISPUTE_HANDLE";
    public static final String DISPUTE_CLOSE = "DISPUTE_CLOSE";
    public static final String ANNOUNCEMENT_PUBLISH = "ANNOUNCEMENT_PUBLISH";
    public static final String ANNOUNCEMENT_OFFLINE = "ANNOUNCEMENT_OFFLINE";
    public static final String ANNOUNCEMENT_DELETE = "ANNOUNCEMENT_DELETE";

    private AdminOperation() {}
}
