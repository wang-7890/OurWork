package com.spring.teamwork.model.VO;

import com.spring.teamwork.model.Enum.RiskLevel;
import com.spring.teamwork.model.Enum.Role;
import com.spring.teamwork.model.Enum.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 管理员用户列表 */
public class AdminUserVO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private Long userId;
        private String username;
        private String nickname;
        private String avatar;
        private Role role;
        private UserStatus status;
        private RiskLevel manualRiskLevel;
        private Integer balance;
        private Integer frozen;
        private LocalDateTime createdAt;
    }
}
