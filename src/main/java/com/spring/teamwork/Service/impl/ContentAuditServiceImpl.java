package com.spring.teamwork.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spring.teamwork.Exception.common.BizException;
import com.spring.teamwork.Mapper.ContractAuditMapper;
import com.spring.teamwork.Mapper.ContractMapper;
import com.spring.teamwork.Mapper.SysUserMapper;
import com.spring.teamwork.Service.AdminAuditService;
import com.spring.teamwork.Service.ContentAuditService;
import com.spring.teamwork.Service.NoticeService;
import com.spring.teamwork.common.AdminOperation;
import com.spring.teamwork.model.DTO.AdminAuditRequest;
import com.spring.teamwork.model.Entity.BetContract;
import com.spring.teamwork.model.Entity.ContractAudit;
import com.spring.teamwork.model.Entity.SysUser;
import com.spring.teamwork.model.Enum.AuditAction;
import com.spring.teamwork.model.Enum.AuditType;
import com.spring.teamwork.model.Enum.ContractAuditStatus;
import com.spring.teamwork.model.Enum.ContractCategory;
import com.spring.teamwork.model.Enum.ContractStatus;
import com.spring.teamwork.model.Enum.NotificationType;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.VO.AdminAuditVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContentAuditServiceImpl implements ContentAuditService {

    private final ContractMapper contractMapper;
    private final SysUserMapper sysUserMapper;
    private final ContractAuditMapper contractAuditMapper;
    private final NoticeService noticeService;
    private final AdminAuditService adminAuditService;

    @Override
    public PageVO<AdminAuditVO.ContractItem> pageCandidates(Integer page, Integer size,
                                                            ContractAuditStatus auditStatus,
                                                            ContractStatus status,
                                                            ContractCategory category,
                                                            String keyword) {
        LambdaQueryWrapper<BetContract> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            qw.like(BetContract::getTitle, keyword.trim());
        }
        if (auditStatus != null) {
            qw.eq(BetContract::getAuditStatus, auditStatus);
        }
        if (status != null) {
            qw.eq(BetContract::getStatus, status);
        }
        if (category != null) {
            qw.eq(BetContract::getCategory, category);
        }
        qw.orderByDesc(BetContract::getCreatedAt);

        Page<BetContract> p = contractMapper.selectPage(new Page<>(page, size), qw);
        List<AdminAuditVO.ContractItem> records = new ArrayList<>();
        for (BetContract c : p.getRecords()) {
            records.add(buildContractItem(c));
        }
        return new PageVO<>(p.getTotal(), p.getCurrent(), p.getSize(), records);
    }

    @Override
    public PageVO<AdminAuditVO.Record> pageRecords(Integer page, Integer size, Long contractId) {
        LambdaQueryWrapper<ContractAudit> qw = new LambdaQueryWrapper<>();
        qw.eq(ContractAudit::getAuditType, AuditType.CONTENT);
        if (contractId != null) {
            qw.eq(ContractAudit::getContractId, contractId);
        }
        qw.orderByDesc(ContractAudit::getAuditedAt);

        Page<ContractAudit> p = contractAuditMapper.selectPage(new Page<>(page, size), qw);
        List<AdminAuditVO.Record> records = new ArrayList<>();
        for (ContractAudit a : p.getRecords()) {
            records.add(buildRecord(a));
        }
        return new PageVO<>(p.getTotal(), p.getCurrent(), p.getSize(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long contractId, AdminAuditRequest req, Long adminId) {
        BetContract contract = contractMapper.selectById(contractId);
        if (contract == null) {
            throw new BizException("合约不存在", 404);
        }

        ContractAudit record = new ContractAudit();
        record.setContractId(contractId);
        record.setAuditType(AuditType.CONTENT);
        record.setViolationType(req.getAction() == AuditAction.PASS ? null : req.getViolationType());
        record.setReason(req.getReason());
        record.setAction(req.getAction());
        record.setAuditorId(adminId);
        record.setAuditedAt(LocalDateTime.now());
        contractAuditMapper.insert(record);

        if (req.getAction() == AuditAction.TAKEDOWN) {
            contractMapper.update(null,
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BetContract>()
                            .eq(BetContract::getId, contractId)
                            .set(BetContract::getAuditStatus, ContractAuditStatus.TAKEN_DOWN)
                            .set(BetContract::getAuditReason, req.getReason()));
            noticeService.sendNotification(contract.getUserId(),
                    "你的合约「" + contract.getTitle() + "」因违规内容被下架",
                    contractId, NotificationType.CONTENT_VIOLATION);
        }

        adminAuditService.log(adminId, AdminOperation.AUDIT_CONTENT, "CONTRACT", contractId,
                "内容审核 " + req.getAction() + " " + contract.getTitle());
    }

    private AdminAuditVO.ContractItem buildContractItem(BetContract c) {
        String ownerNickname = null;
        SysUser owner = sysUserMapper.selectById(c.getUserId());
        if (owner != null) {
            ownerNickname = owner.getNickname();
        }
        return AdminAuditVO.ContractItem.builder()
                .contractId(c.getId())
                .title(c.getTitle())
                .description(c.getDescription())
                .category(c.getCategory())
                .status(c.getStatus())
                .deposit(c.getDeposit())
                .deadline(c.getDeadline())
                .userId(c.getUserId())
                .nickname(ownerNickname)
                .auditStatus(c.getAuditStatus())
                .auditReason(c.getAuditReason())
                .proofSubmitted(c.getProofSubmittedAt() != null)
                .proofSubmittedAt(c.getProofSubmittedAt())
                .createdAt(c.getCreatedAt())
                .build();
    }

    private AdminAuditVO.Record buildRecord(ContractAudit a) {
        String contractTitle = null;
        BetContract c = contractMapper.selectById(a.getContractId());
        if (c != null) {
            contractTitle = c.getTitle();
        }
        String auditorNickname = null;
        SysUser auditor = sysUserMapper.selectById(a.getAuditorId());
        if (auditor != null) {
            auditorNickname = auditor.getNickname();
        }
        return AdminAuditVO.Record.builder()
                .id(a.getId())
                .contractId(a.getContractId())
                .contractTitle(contractTitle)
                .auditType(a.getAuditType())
                .violationType(a.getViolationType())
                .reason(a.getReason())
                .action(a.getAction())
                .auditorId(a.getAuditorId())
                .auditorNickname(auditorNickname)
                .auditedAt(a.getAuditedAt())
                .build();
    }
}
