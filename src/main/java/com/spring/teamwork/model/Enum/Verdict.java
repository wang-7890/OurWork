package com.spring.teamwork.model.Enum;

/**
 * 投票选项 + 结算结果。
 * SUCCESS/FAIL 是见证人投票的取值；FAILED 仅为 settle_result 列的冗余映射
 * （数据库设计文档 2.2：settle_result 存 SUCCESS/FAILED，实体复用本枚举映射该列）。
 * 投票业务只允许投 SUCCESS/FAIL，FAILED 不会作为投票值写入 bet_vote。
 */
public enum Verdict {
    SUCCESS,
    FAIL,
    FAILED
}
