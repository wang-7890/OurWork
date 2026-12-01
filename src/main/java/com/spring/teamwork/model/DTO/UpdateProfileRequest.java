package com.spring.teamwork.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 修改个人资料请求（当前仅支持昵称） */
@Data
public class UpdateProfileRequest {

    @NotBlank
    @Size(max = 30)
    private String nickname;
}
