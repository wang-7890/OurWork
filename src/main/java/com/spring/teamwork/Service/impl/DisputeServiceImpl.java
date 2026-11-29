package com.spring.teamwork.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spring.teamwork.Exception.common.BizException;
import com.spring.teamwork.Mapper.ContractMapper;
import com.spring.teamwork.Mapper.DisputeTicketMapper;
import com.spring.teamwork.Mapper.SysUserMapper;
import com.spring.teamwork.Service.AdminAuditService;
import com.spring.teamwork.Service.DisputeService;
import com.spring.teamwork.Service.NoticeService;
import com.spring.teamwork.Service.SettlementService;
import com.spring.teamwork.common.AdminOperation;
import com.spring.teamwork.model.DTO.DisputeCreateRequest;
import com.spring.teamwork.model.DTO.DisputeHandleRequest;
import com.spring.teamwork.model.Entity.BetContract;
import com.spring.teamwork.model.Entity.DisputeTicket;
import com.spring.teamwork.model.Entity.SysUser;
import com.spring.teamwork.model.Enum.ContractStatus;
import com.spring.teamwork.model.Enum.NotificationType;
import com.spring.teamwork.model.Enum.TicketStatus;
import com.spring.teamwork.model.Enum.Verdict;
import com.spring.teamwork.model.Enum.VerdictSource;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.VO.DisputeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DisputeServiceImpl implements DisputeService {

    private final DisputeTicketMapper disputeTicketMapper;
    private final ContractMapper contractMapper;
    private final SysUserMapper sysUserMapper;
    private final NoticeService noticeService;
    private final AdminAuditService adminAuditService;
    private final SettlementService settlementService;

    @Override
    public PageVO<DisputeVO.Item> page(Integer page, Integer size, TicketStatus status, Long contractId) {
        LambdaQueryWrapper<DisputeTicket> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(DisputeTicket::getStatus, status);
        }
        if (contractId != null) {
            qw.eq(DisputeTicket::getContractId, contractId);
        }
        qw.orderByDesc(DisputeTicket::getCreatedAt);

        Page<DisputeTicket> p = disputeTicketMapper.selectPage(new Page<>(page, size), qw);
        List<DisputeVO.Item> records = new ArrayList<>();
        for (DisputeTicket t : p.getRecords()) {
            records.add(buildItem(t));
        }
        return new PageVO<>(p.getTotal(), p.getCurrent(), p.getSize(), records);
    }

    @Override
    public DisputeVO.Detail getDetail(Long id) {
        DisputeTicket t = require(id);
        return buildDetail(t);
    }

    @Override
    public DisputeVO.Detail create(Long adminId, DisputeCreateRequest req) {
        BetContract contract = contractMapper.selectById(req.getContractId());
        if (contract == null) {
            throw new BizException("合约不存在", 404);
        }
        DisputeTicket t = new DisputeTicket();
        t.setContractId(req.getContractId());
        t.setApplicantId(adminId);
        t.setTitle(req.getTitle().trim());
        t.setDescription(req.getDescription());
        t.setStatus(TicketStatus.OPEN);
        disputeTicketMapper.insert(t);
        return buildDetail(t);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DisputeVO.Detail handle(Long id, DisputeHandleRequest req, Long adminId) {
        DisputeTicket t = require(id);
        if (t.getStatus() == TicketStatus.RESOLVED || t.getStatus() == TicketStatus.CLOSED) {
            throw new BizException("工单已处理，不可重复裁定", 409);
        }

        t.setResult(req.getResult());
        t.setResultNote(req.getResultNote());
        t.setHandledBy(adminId);
        t.setHandledAt(LocalDateTime.now());
        t.setStatus(TicketStatus.RESOLVED);

        // 若给出裁定结果且目标合约仍处于 VOTING，触发结算（管理员裁决）
        if (req.getResult() != null) {
            BetContract contract = contractMapper.selectById(t.getContractId());
            if (contract != null && contract.getStatus() == ContractStatus.VOTING) {
                ContractStatus target = req.getResult() == Verdict.SUCCESS
                        ? ContractStatus.SUCCESS : ContractStatus.FAILED;
                settlementService.settle(contract.getId(), target, VerdictSource.ADMIN, adminId);
            }
            // 通知申请人
            if (t.getApplicantId() != null) {
                noticeService.sendNotification(t.getApplicantId(),
                        "你的争议工单「" + t.getTitle() + "」已裁定",
                        t.getContractId(), NotificationType.DISPUTE_RESOLVED);
            }
        }

        disputeTicketMapper.updateById(t);
        adminAuditService.log(adminId, AdminOperation.DISPUTE_HANDLE, "TICKET", id,
                "裁定工单 result=" + req.getResult());
        return buildDetail(t);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(Long id, Long adminId) {
        DisputeTicket t = require(id);
        if (t.getStatus() == TicketStatus.RESOLVED || t.getStatus() == TicketStatus.CLOSED) {
            throw new BizException("工单已处理，不可重复关闭", 409);
        }
        t.setStatus(TicketStatus.CLOSED);
        t.setHandledBy(adminId);
        t.setHandledAt(LocalDateTime.now());
        disputeTicketMapper.updateById(t);
        adminAuditService.log(adminId, AdminOperation.DISPUTE_CLOSE, "TICKET", id, "关闭工单");
    }

    private DisputeTicket require(Long id) {
        DisputeTicket t = disputeTicketMapper.selectById(id);
        if (t == null) {
            throw new BizException("工单不存在", 404);
        }
        return t;
    }

    private String contractTitle(Long contractId) {
        BetContract c = contractMapper.selectById(contractId);
        return c != null ? c.getTitle() : null;
    }

    private String nickname(Long userId) {
        if (userId == null) {
            return null;
        }
        SysUser u = sysUserMapper.selectById(userId);
        return u != null ? u.getNickname() : null;
    }

    private DisputeVO.Item buildItem(DisputeTicket t) {
        return DisputeVO.Item.builder()
                .id(t.getId())
                .contractId(t.getContractId())
                .contractTitle(contractTitle(t.getContractId()))
                .applicantId(t.getApplicantId())
                .applicantNickname(nickname(t.getApplicantId()))
                .title(t.getTitle())
                .status(t.getStatus())
                .result(t.getResult())
                .handledBy(t.getHandledBy())
                .handlerNickname(nickname(t.getHandledBy()))
                .handledAt(t.getHandledAt())
                .createdAt(t.getCreatedAt())
                .build();
    }

    private DisputeVO.Detail buildDetail(DisputeTicket t) {
        return DisputeVO.Detail.builder()
                .id(t.getId())
                .contractId(t.getContractId())
                .contractTitle(contractTitle(t.getContractId()))
                .applicantId(t.getApplicantId())
                .applicantNickname(nickname(t.getApplicantId()))
                .title(t.getTitle())
                .description(t.getDescription())
                .status(t.getStatus())
                .result(t.getResult())
                .resultNote(t.getResultNote())
                .handledBy(t.getHandledBy())
                .handlerNickname(nickname(t.getHandledBy()))
                .handledAt(t.getHandledAt())
                .createdAt(t.getCreatedAt())
                .build();
    }
}
