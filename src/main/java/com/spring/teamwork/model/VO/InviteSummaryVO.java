package com.spring.teamwork.model.VO;

import com.spring.teamwork.model.Enum.ContractCategory;
import com.spring.teamwork.model.Enum.ContractStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 邀请链接对应的合约摘要（用于 WitnessAccept 页面展示，公开接口） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InviteSummaryVO {
    private Long contractId;
    private String title;
    /** 验收标准（来自 BetContract.description） */
    private String acceptCriteria;
    private ContractCategory category;
    private ContractStatus status;
    private String ownerNickname;
    private Integer deposit;
    private LocalDateTime deadline;

    /** 当前登录用户视角下的状态（未登录时全为 false） */
    private Boolean isOwner;
    private Boolean alreadyWitness;
}
