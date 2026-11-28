package com.spring.teamwork.model.Enum;

/**
 * 裁决来源（问题1：区分见证人裁决 / 管理员兜底裁决）。
 * 记录在 bet_contract.verdict_source，字符串存库（与 ContractStatus 等枚举一致）。
 */
public enum VerdictSource {
    /** 见证人投票裁决 */
    WITNESS,
    /** 管理员兜底裁决（无见证人合约） */
    ADMIN
}
