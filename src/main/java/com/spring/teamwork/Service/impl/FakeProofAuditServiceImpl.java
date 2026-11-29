package com.spring.teamwork.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spring.teamwork.Exception.common.BizException;
import com.spring.teamwork.Mapper.ContractAuditMapper;
import com.spring.teamwork.Mapper.ContractMapper;
import com.spring.teamwork.Mapper.SysUserMapper;
import com.spring.teamwork.Service.AdminAuditService;
import com.spring.teamwork.Service.FakeProofAuditService;
import com.spring.teamwork.Service.NoticeService;
import com.spring.teamwork.common.AdminOperation;
import com.spring.teamwork.model.DTO.AdminAuditRequest;
import com.spring.teamwork.model.Entity.BetContract;
import com.spring.teamwork.model.Entity.ContractAudit;
import com.spring.teamwork.model.Entity.SysUser;
import com.spring.teamwork.model.Enum.AuditAction;
import com.spring.teamwork.model.Enum.AuditType;
import com.spring.teamwork.model.Enum.ContractAuditStatus;
import com.spring.teamwork.model.Enum.NotificationType;
import com.spring.teamwork.model.Enum.RiskLevel;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.VO.AdminAuditVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FakeProofAuditServiceImpl implements FakeProofAuditService {

    private final ContractMapper contractMapper;
    private final SysUserMapper sysUserMapper;
    private final ContractAuditMapper contractAuditMapper;
    private final NoticeService noticeService;
    private final AdminAuditService adminAuditService;

    @Override
    public PageVO<AdminAuditVO.ContractItem> pageCandidates(Integer page, Integer size) {
        LambdaQueryWrapper<BetContract> qw = new LambdaQueryWrapper<>();
        qw.isNotNull(BetContract::getProofSubmittedAt)
                .orderByDesc(BetContract::getCreatedAt);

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
        qw.eq(ContractAudit::getAuditType, AuditType.FAKE_PROOF);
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
        record.setAuditType(AuditType.FAKE_PROOF);
        record.setViolationType(req.getAction() == AuditAction.PASS ? null : req.getViolationType());
        record.setReason(req.getReason());
        record.setAction(req.getAction());
        record.setAuditorId(adminId);
        record.setAuditedAt(LocalDateTime.now());
        contractAuditMapper.insert(record);

        // FLAG/TAKEDOWN：下架 + 通知 + 上调手动风险等级（HIGH）
        if (req.getAction() == AuditAction.FLAG || req.getAction() == AuditAction.TAKEDOWN) {
            contractMapper.update(null,
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<BetContract>()
                            .eq(BetContract::getId, contractId)
                            .set(BetContract::getAuditStatus, ContractAuditStatus.TAKEN_DOWN)
                            .set(BetContract::getAuditReason, req.getReason()));

            noticeService.sendNotification(contract.getUserId(),
                    "你的合约「" + contract.getTitle() + "」因虚假履约被核查标记",
                    contractId, NotificationType.FAKE_PROOF_VIOLATION);

            SysUser owner = sysUserMapper.selectById(contract.getUserId());
            if (owner != null) {
                owner.setManualRiskLevel(RiskLevel.HIGH);
                sysUserMapper.updateById(owner);
            }
        }

        adminAuditService.log(adminId, AdminOperation.AUDIT_FAKE_PROOF, "CONTRACT", contractId,
                "虚假履约核查 " + req.getAction() + " " + contract.getTitle());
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
