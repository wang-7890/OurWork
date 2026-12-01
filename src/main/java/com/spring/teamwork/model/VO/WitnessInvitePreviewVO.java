package com.spring.teamwork.model.VO;

import com.spring.teamwork.model.Enum.ContractCategory;
import com.spring.teamwork.model.Enum.ContractStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 见证邀请预览 VO（接受邀请页加载时展示）。
 * 内部接口 GET /api/witness-invites/{inviteCode} 的响应，接口文档未收录，联调时补充
 */
@Data
public class WitnessInvitePreviewVO {

    private Long contractId;

    private String title;

    private ContractCategory category;

    private ContractStatus status;

    /** 验收标准（即合约描述） */
    private String acceptCriteria;

    private String ownerNickname;

    private Integer deposit;

    private LocalDateTime deadline;

    /** 已接受邀请的见证人 userId 列表 */
    private List<Long> witnesses;

    /** 当前登录人是否已是该合约见证人 */
    private Boolean alreadyWitness;

    /** 当前登录人是否是合约创建者（创建者不能见证自己的合约） */
    private Boolean isOwner;
}
