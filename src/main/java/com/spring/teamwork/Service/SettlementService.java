package com.spring.teamwork.Service;

import com.spring.teamwork.model.Enum.ContractStatus;
import com.spring.teamwork.model.Enum.VerdictSource;

/**
 * 定时任务服务
 */
public interface SettlementService {

    /**
     * 结算合约，并记录裁决来源与裁决人。
     *
     * @param result 合约终态（SUCCESS / FAILED）
     * @param source 裁决来源（WITNESS 见证人投票 / ADMIN 管理员兜底）
     * @param verdictBy 裁决人 ID（ADMIN 时传管理员 ID，WITNESS 时传 null）
     */
    void settle(Long contractId, ContractStatus result, VerdictSource source, Long verdictBy);

    /**
     * 到期扫描，ACTIVE 且 deadline < now → VOTING，给见证人发裁决通知，30s执行一次
     */
    void expireScan();

    /**
     * 超时裁决，VOTING 超过 24 小时 → FAILED 结算，需要调用settle,10分钟执行一次
     */
    void timeoutSettle();

    /**
     * 围观数落库，Redis viewCount 增量写入 MySQL
     */
    void viewCountFlush();
}
