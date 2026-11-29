package com.spring.teamwork.Controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.spring.teamwork.Service.FakeProofAuditService;
import com.spring.teamwork.model.DTO.AdminAuditRequest;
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
public class FakeProofAuditController {

    private final FakeProofAuditService fakeProofAuditService;

    @GetMapping("/fake-proof-candidates")
    public Result<PageVO<AdminAuditVO.ContractItem>> candidates(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        size = Math.min(size, 50);
        return Result.ok(fakeProofAuditService.pageCandidates(page, size));
    }

    @GetMapping("/fake-proof-records")
    public Result<PageVO<AdminAuditVO.Record>> records(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long contractId) {
        size = Math.min(size, 50);
        return Result.ok(fakeProofAuditService.pageRecords(page, size, contractId));
    }

    @PostMapping("/{contractId}/fake-proof-audit")
    public Result<Void> audit(@PathVariable Long contractId,
                              @Valid @RequestBody AdminAuditRequest req) {
        fakeProofAuditService.audit(contractId, req, StpUtil.getLoginIdAsLong());
        return Result.ok();
    }
}
