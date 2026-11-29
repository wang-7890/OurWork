package com.spring.teamwork.model.Enum;

/** 通知类型 */
public enum NotificationType {
    WITNESS_INVITE,     // 见证邀请
    WITNESS_ACCEPTED,   // 见证人已接受
    VERDICT_REQUEST,    // 裁决请求
    CONTRACT_SETTLED,   // 结算结果
    CONTENT_VIOLATION,      // 内容违规下架
    FAKE_PROOF_VIOLATION,   // 虚假履约核查违规
    ACCOUNT_BANNED,         // 账号被封禁
    ACCOUNT_UNBANNED,       // 账号解封
    DISPUTE_RESOLVED        // 争议裁决结果
}
