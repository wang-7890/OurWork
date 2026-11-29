package com.spring.teamwork.Controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.spring.teamwork.Service.AnnouncementService;
import com.spring.teamwork.model.DTO.AnnouncementRequest;
import com.spring.teamwork.model.Enum.AnnouncementStatus;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.Result;
import com.spring.teamwork.model.VO.AnnouncementVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 平台公告管理端接口（仅管理员） */
@RestController
@RequestMapping("/api/admin/announcements")
@RequiredArgsConstructor
@SaCheckRole("ADMIN")
public class AdminAnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    public Result<PageVO<AnnouncementVO.AdminItem>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) AnnouncementStatus status) {
        size = Math.min(size, 50);
        return Result.ok(announcementService.pageAdmin(page, size, status));
    }

    @PostMapping
    public Result<AnnouncementVO.AdminItem> create(@Valid @RequestBody AnnouncementRequest req) {
        return Result.ok(announcementService.create(StpUtil.getLoginIdAsLong(), req));
    }

    @PutMapping("/{id}")
    public Result<AnnouncementVO.AdminItem> update(@PathVariable Long id,
                                                   @Valid @RequestBody AnnouncementRequest req) {
        return Result.ok(announcementService.update(id, req, StpUtil.getLoginIdAsLong()));
    }

    @PostMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        announcementService.publish(id, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }

    @PostMapping("/{id}/offline")
    public Result<Void> offline(@PathVariable Long id) {
        announcementService.offline(id, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        announcementService.delete(id, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }
}
