package com.spring.teamwork.model.VO;

import com.spring.teamwork.model.Enum.AuditAction;
import com.spring.teamwork.model.Enum.AuditType;
import com.spring.teamwork.model.Enum.ContractAuditStatus;
import com.spring.teamwork.model.Enum.ContractCategory;
import com.spring.teamwork.model.Enum.ContractStatus;
import com.spring.teamwork.model.Enum.ViolationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 管理员审核相关 VO */
public class AdminAuditVO {

    /** 审核记录列表项 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Record {
        private Long id;
        private Long contractId;
        private String contractTitle;
        private AuditType auditType;
        private ViolationType violationType;
        private String reason;
        private AuditAction action;
        private Long auditorId;
        private String auditorNickname;
        private LocalDateTime auditedAt;
    }

    /** 待审核/待核查候选合约列表项 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContractItem {
        private Long contractId;
        private String title;
        private String description;
        private ContractCategory category;
        private ContractStatus status;
        private Integer deposit;
        private LocalDateTime deadline;
        private Long userId;
        private String nickname;
        private ContractAuditStatus auditStatus;
        private String auditReason;
        private Boolean proofSubmitted;
        private LocalDateTime proofSubmittedAt;
        private LocalDateTime createdAt;
    }
}
