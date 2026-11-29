package com.spring.teamwork.model.DTO;

import com.spring.teamwork.model.Enum.Verdict;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 争议工单裁定入参 */
@Data
public class DisputeHandleRequest {

    /** 裁定结果 SUCCESS/FAIL；null 表示仅关闭不裁定 */
    private Verdict result;

    @Size(max = 500, message = "裁定说明最长 500 字")
    private String resultNote;
}
