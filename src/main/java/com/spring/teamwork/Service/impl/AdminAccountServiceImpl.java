package com.spring.teamwork.Service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spring.teamwork.Exception.common.BizException;
import com.spring.teamwork.Mapper.SysUserMapper;
import com.spring.teamwork.Service.AdminAccountService;
import com.spring.teamwork.Service.AdminAuditService;
import com.spring.teamwork.Service.NoticeService;
import com.spring.teamwork.common.AdminOperation;
import com.spring.teamwork.model.Entity.SysUser;
import com.spring.teamwork.model.Enum.NotificationType;
import com.spring.teamwork.model.Enum.Role;
import com.spring.teamwork.model.Enum.UserStatus;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.VO.AdminUserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminAccountServiceImpl implements AdminAccountService {

    private final SysUserMapper sysUserMapper;
    private final NoticeService noticeService;
    private final AdminAuditService adminAuditService;

    @Override
    public PageVO<AdminUserVO.Item> pageUsers(Integer page, Integer size, String keyword, Role role, UserStatus status) {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like(SysUser::getUsername, keyword.trim())
                    .or().like(SysUser::getNickname, keyword.trim()));
        }
        if (role != null) {
            qw.eq(SysUser::getRole, role);
        }
        if (status != null) {
            qw.eq(SysUser::getStatus, status);
        }
        qw.orderByAsc(SysUser::getId);

        Page<SysUser> userPage = sysUserMapper.selectPage(new Page<>(page, size), qw);

        List<AdminUserVO.Item> records = new ArrayList<>();
        for (SysUser u : userPage.getRecords()) {
            records.add(AdminUserVO.Item.builder()
                    .userId(u.getId())
                    .username(u.getUsername())
                    .nickname(u.getNickname())
                    .avatar(u.getAvatar())
                    .role(u.getRole())
                    .status(u.getStatus())
                    .manualRiskLevel(u.getManualRiskLevel())
                    .balance(u.getBalance())
                    .frozen(u.getFrozen())
                    .createdAt(u.getCreatedAt())
                    .build());
        }
        return new PageVO<>(userPage.getTotal(), userPage.getCurrent(), userPage.getSize(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void ban(Long userId, Long adminId) {
        SysUser target = requireUser(userId);
        if (target.getId().equals(adminId)) {
            throw new BizException("不能封禁自己", 409);
        }
        if (target.getRole() == Role.ADMIN) {
            throw new BizException("不能封禁管理员账号", 403);
        }
        target.setStatus(UserStatus.BANNED);
        sysUserMapper.updateById(target);
        StpUtil.logout(userId);  // 踢下线
        noticeService.sendNotification(userId, "你的账号已被封禁", null, NotificationType.ACCOUNT_BANNED);
        adminAuditService.log(adminId, AdminOperation.BAN_USER, "USER", userId, "封禁账号 " + target.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unban(Long userId, Long adminId) {
        SysUser target = requireUser(userId);
        target.setStatus(UserStatus.NORMAL);
        sysUserMapper.updateById(target);
        noticeService.sendNotification(userId, "你的账号已解封", null, NotificationType.ACCOUNT_UNBANNED);
        adminAuditService.log(adminId, AdminOperation.UNBAN_USER, "USER", userId, "解封账号 " + target.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void promote(Long userId, Long adminId) {
        SysUser target = requireUser(userId);
        target.setRole(Role.ADMIN);
        sysUserMapper.updateById(target);
        adminAuditService.log(adminId, AdminOperation.PROMOTE_ADMIN, "USER", userId, "提权为管理员 " + target.getUsername());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void demote(Long userId, Long adminId) {
        SysUser target = requireUser(userId);
        if (target.getId().equals(adminId)) {
            throw new BizException("不能对自己降权", 409);
        }
        if (target.getRole() != Role.ADMIN) {
            throw new BizException("该账号不是管理员", 409);
        }
        // 不能降级最后一个管理员（含封禁管理员不计数）
        Long adminCount = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getRole, Role.ADMIN)
                        .eq(SysUser::getStatus, UserStatus.NORMAL)
        );
        if (adminCount != null && adminCount <= 1) {
            throw new BizException("不能降级最后一名管理员", 409);
        }
        target.setRole(Role.USER);
        sysUserMapper.updateById(target);
        adminAuditService.log(adminId, AdminOperation.DEMOTE_ADMIN, "USER", userId, "降权为普通用户 " + target.getUsername());
    }

    private SysUser requireUser(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在", 404);
        }
        return user;
    }
}
