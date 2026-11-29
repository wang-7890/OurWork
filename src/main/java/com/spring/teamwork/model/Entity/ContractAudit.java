package com.spring.teamwork.model.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.spring.teamwork.model.Enum.AuditAction;
import com.spring.teamwork.model.Enum.AuditType;
import com.spring.teamwork.model.Enum.ViolationType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 合约审核记录（内容审核 + 虚假履约核查），只增不改，不继承 BaseEntity。
 */
@Data
@TableName("sys_contract_audit")
public class ContractAudit {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long contractId;

    private AuditType auditType;

    private ViolationType violationType;

    private String reason;

    private AuditAction action;

    private Long auditorId;

    private LocalDateTime auditedAt;
}
