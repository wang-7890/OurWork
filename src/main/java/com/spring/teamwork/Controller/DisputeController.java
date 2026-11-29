package com.spring.teamwork.Controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.spring.teamwork.Service.DisputeService;
import com.spring.teamwork.model.DTO.DisputeCreateRequest;
import com.spring.teamwork.model.DTO.DisputeHandleRequest;
import com.spring.teamwork.model.Enum.TicketStatus;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.Result;
import com.spring.teamwork.model.VO.DisputeVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/disputes")
@RequiredArgsConstructor
@SaCheckRole("ADMIN")
public class DisputeController {

    private final DisputeService disputeService;

    @GetMapping
    public Result<PageVO<DisputeVO.Item>> page(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) Long contractId) {
        size = Math.min(size, 50);
        return Result.ok(disputeService.page(page, size, status, contractId));
    }

    @GetMapping("/{id}")
    public Result<DisputeVO.Detail> detail(@PathVariable Long id) {
        return Result.ok(disputeService.getDetail(id));
    }

    @PostMapping
    public Result<DisputeVO.Detail> create(@Valid @RequestBody DisputeCreateRequest req) {
        return Result.ok(disputeService.create(StpUtil.getLoginIdAsLong(), req));
    }

    @PostMapping("/{id}/handle")
    public Result<DisputeVO.Detail> handle(@PathVariable Long id,
                                           @Valid @RequestBody DisputeHandleRequest req) {
        return Result.ok(disputeService.handle(id, req, StpUtil.getLoginIdAsLong()));
    }

    @PostMapping("/{id}/close")
    public Result<Void> close(@PathVariable Long id) {
        disputeService.close(id, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }
}
