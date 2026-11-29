package com.spring.teamwork.Controller;

import com.spring.teamwork.Service.AnnouncementService;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.Result;
import com.spring.teamwork.model.VO.AnnouncementVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 平台公告 C 端公开读接口（无需登录，SaTokenConfig 已放行） */
@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    @GetMapping
    public Result<PageVO<AnnouncementVO.Item>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        size = Math.min(size, 50);
        return Result.ok(announcementService.pagePublic(page, size));
    }

    @GetMapping("/{id}")
    public Result<AnnouncementVO.Detail> detail(@PathVariable Long id) {
        return Result.ok(announcementService.getPublic(id));
    }
}
