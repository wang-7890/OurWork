package com.spring.teamwork.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 管理员发起争议工单入参 */
@Data
public class DisputeCreateRequest {

    @NotNull(message = "合约 ID 不能为空")
    private Long contractId;

    @NotBlank(message = "争议事由不能为空")
    @Size(max = 100, message = "事由摘要最长 100 字")
    private String title;

    @Size(max = 500, message = "争议详情最长 500 字")
    private String description;
}
