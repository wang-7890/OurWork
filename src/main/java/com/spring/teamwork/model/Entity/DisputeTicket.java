package com.spring.teamwork.model.Entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.spring.teamwork.model.Enum.TicketStatus;
import com.spring.teamwork.model.Enum.Verdict;
import lombok.Data;

import java.time.LocalDateTime;

/** 争议仲裁工单 */
@Data
@TableName("sys_dispute_ticket")
public class DisputeTicket extends BaseEntity {

    private Long contractId;

    private Long applicantId;

    private String title;

    private String description;

    private TicketStatus status;

    /** 裁定结果：SUCCESS/FAIL，可空=未裁定 */
    private Verdict result;

    private String resultNote;

    private Long handledBy;

    private LocalDateTime handledAt;
}
