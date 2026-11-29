package com.spring.teamwork.Controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.spring.teamwork.Service.ContentAuditService;
import com.spring.teamwork.model.DTO.AdminAuditRequest;
import com.spring.teamwork.model.Enum.ContractAuditStatus;
import com.spring.teamwork.model.Enum.ContractCategory;
import com.spring.teamwork.model.Enum.ContractStatus;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.Result;
import com.spring.teamwork.model.VO.AdminAuditVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/contracts")
@RequiredArgsConstructor
@SaCheckRole("ADMIN")
public class ContentAuditController {

    private final ContentAuditService contentAuditService;

    @GetMapping("/audit-candidates")
    public Result<PageVO<AdminAuditVO.ContractItem>> candidates(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) ContractAuditStatus auditStatus,
            @RequestParam(required = false) ContractStatus status,
            @RequestParam(required = false) ContractCategory category,
            @RequestParam(required = false) String keyword) {
        size = Math.min(size, 50);
        return Result.ok(contentAuditService.pageCandidates(page, size, auditStatus, status, category, keyword));
    }

    @GetMapping("/audit-records")
    public Result<PageVO<AdminAuditVO.Record>> records(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long contractId) {
        size = Math.min(size, 50);
        return Result.ok(contentAuditService.pageRecords(page, size, contractId));
    }

    @PostMapping("/{contractId}/audit")
    public Result<Void> audit(@PathVariable Long contractId,
                              @Valid @RequestBody AdminAuditRequest req) {
        contentAuditService.audit(contractId, req, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }
}
