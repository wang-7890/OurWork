package com.spring.teamwork.model.Enum;

/** 违规类型（内容审核与虚假核查共用） */
public enum ViolationType {
    CONTENT_ILLEGAL,   // 违法违规信息
    CONTENT_SPAM,      // 垃圾/广告
    CONTENT_ABUSE,     // 辱骂/攻击性内容
    CONTENT_OTHER,     // 其他内容违规
    FAKE_PROOF,        // 凭证造假
    FAKE_IMAGE         // 凭证图片伪造
}
