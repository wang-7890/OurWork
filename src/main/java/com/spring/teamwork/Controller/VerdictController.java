package com.spring.teamwork.Controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.spring.teamwork.Service.VerdictService;
import com.spring.teamwork.model.DTO.VoteRequest;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.Result;
import com.spring.teamwork.model.VO.VerdictVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class VerdictController {
    private final VerdictService verdictService;

    @GetMapping("/verdicts/pending")
    public Result<PageVO<VerdictVO.PendingItem>> pending(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        size = Math.min(size, 50);
        return Result.ok(verdictService.pagePending(StpUtil.getLoginIdAsLong(), page, size));
    }

    /** 问题2：我的裁决记录（仅当前登录见证人提交过裁决的合约） */
    @GetMapping("/verdicts/my")
    public Result<PageVO<VerdictVO.MyVerdictRecord>> myVerdicts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        size = Math.min(size, 50);
        return Result.ok(verdictService.pageMyVerdicts(StpUtil.getLoginIdAsLong(), page, size));
    }

    @PostMapping("/contracts/{contractId}/vote")
    public Result<VerdictVO.VoteResponse> vote(@PathVariable Long contractId,
                                       @Valid @RequestBody VoteRequest req) {
        return Result.ok(verdictService.submitVote(contractId, req.getVerdict(),
                req.getComment(), StpUtil.getLoginIdAsLong()));
    }
    @GetMapping("/contracts/{contractId}/votes")
    public Result<VerdictVO.VoteResult> voteResult(@PathVariable Long contractId) {
        return Result.ok(verdictService.getVoteResult(contractId, StpUtil.getLoginIdAsLong()));
    }

    /** 问题1：管理员兜底裁决 - 无见证人的待裁决合约列表 */
    @SaCheckRole("ADMIN")
    @GetMapping("/admin/verdicts/pending")
    public Result<PageVO<VerdictVO.PendingItem>> adminPending(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        size = Math.min(size, 50);
        return Result.ok(verdictService.pageNoWitnessPending(page, size));
    }

    /** 问题1：管理员兜底裁决 - 对无见证人合约直接裁决并结算 */
    @SaCheckRole("ADMIN")
    @PostMapping("/admin/contracts/{contractId}/verdict")
    public Result<VerdictVO.VoteResponse> adminVerdict(@PathVariable Long contractId,
                                                       @Valid @RequestBody VoteRequest req) {
        return Result.ok(verdictService.adminVerdict(contractId, req.getVerdict(),
                req.getComment(), StpUtil.getLoginIdAsLong()));
    }
}

