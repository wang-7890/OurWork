package com.spring.teamwork.model.DTO;

import com.spring.teamwork.model.Enum.AuditAction;
import com.spring.teamwork.model.Enum.ViolationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 管理员审核提交入参（内容审核 / 虚假履约核查共用） */
@Data
public class AdminAuditRequest {

    @NotNull(message = "处置动作不能为空")
    private AuditAction action;

    private ViolationType violationType;

    @Size(max = 500, message = "说明最长 500 字")
    private String reason;
}
