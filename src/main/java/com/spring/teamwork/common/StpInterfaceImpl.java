package com.spring.teamwork.common;

import cn.dev33.satoken.stp.StpInterface;
import com.spring.teamwork.Mapper.SysUserMapper;
import com.spring.teamwork.model.Entity.SysUser;
import com.spring.teamwork.model.Enum.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Sa-Token 角色/权限数据源。
 * 从 sys_user.role 读取当前登录用户的角色，供 @SaCheckRole("ADMIN") 使用。
 */
@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final SysUserMapper sysUserMapper;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 项目暂无细粒度权限，返回空列表
        return new ArrayList<>();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        List<String> roles = new ArrayList<>();
        try {
            SysUser user = sysUserMapper.selectById(Long.valueOf(loginId.toString()));
            if (user != null && user.getRole() != null) {
                roles.add(user.getRole().name());
            }
        } catch (Exception ignored) {
            // 角色缺失时返回空列表，视为普通用户
        }
        return roles;
    }
}
