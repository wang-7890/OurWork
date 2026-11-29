package com.spring.teamwork.Controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.spring.teamwork.Service.AdminAccountService;
import com.spring.teamwork.model.Enum.Role;
import com.spring.teamwork.model.Enum.UserStatus;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.Result;
import com.spring.teamwork.model.VO.AdminUserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@SaCheckRole("ADMIN")
public class AdminAccountController {

    private final AdminAccountService adminAccountService;

    @GetMapping
    public Result<PageVO<AdminUserVO.Item>> pageUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) UserStatus status) {
        size = Math.min(size, 50);
        return Result.ok(adminAccountService.pageUsers(page, size, keyword, role, status));
    }

    @PostMapping("/{userId}/ban")
    public Result<Void> ban(@PathVariable Long userId) {
        adminAccountService.ban(userId, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }

    @PostMapping("/{userId}/unban")
    public Result<Void> unban(@PathVariable Long userId) {
        adminAccountService.unban(userId, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }

    @PostMapping("/{userId}/promote")
    public Result<Void> promote(@PathVariable Long userId) {
        adminAccountService.promote(userId, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }

    @PostMapping("/{userId}/demote")
    public Result<Void> demote(@PathVariable Long userId) {
        adminAccountService.demote(userId, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }
}
