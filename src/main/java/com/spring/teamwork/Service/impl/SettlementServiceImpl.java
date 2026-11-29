package com.spring.teamwork.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.spring.teamwork.Exception.common.BizException;
import com.spring.teamwork.Mapper.*;
import com.spring.teamwork.Service.NoticeService;
import com.spring.teamwork.Service.SettlementService;
import com.spring.teamwork.model.Entity.*;
import com.spring.teamwork.model.Enum.ContractStatus;
import com.spring.teamwork.model.Enum.NotificationType;
import com.spring.teamwork.model.Enum.TransactionType;
import com.spring.teamwork.model.Enum.Verdict;
import com.spring.teamwork.model.Enum.VerdictSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class SettlementServiceImpl implements SettlementService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private PlatformTransactionManager transactionManager;
    @Autowired
    private ContractMapper contractMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private BetContractWitnessMapper betContractWitnessMapper;
    @Autowired
    private SysNotificationMapper sysNotificationMapper;
    @Autowired
    private AccTransactionMapper accTransactionMapper;
    @Autowired
    private NoticeService noticeService;



    // 兼容旧调用（超时结算等内部路径）：默认视为见证人裁决，裁决人留空
    public void settle(Long contractId, ContractStatus result) {
        settle(contractId, result, VerdictSource.WITNESS, null);
    }

    @Override
    public void settle(Long contractId, ContractStatus result, VerdictSource source, Long verdictBy) {
        Boolean ok = stringRedisTemplate.opsForValue().setIfAbsent("contract:settle:lock:"+contractId,"1", Duration.ofSeconds(10));
        if (!Boolean.TRUE.equals(ok)){
            log.warn("[settle] 结算锁被占用，跳过 contractId={}", contractId);
            return;
        }
        log.info("[settle] 拿到结算锁 contractId={}", contractId);
        try {
            TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
            transactionTemplate.executeWithoutResult(status -> doSettle(contractId, result, source, verdictBy));
        } catch (Exception e) {
            log.error("[settle] 结算异常 contractId={}", contractId, e);
            throw e;
        } finally {
            stringRedisTemplate.delete("contract:settle:lock:"+contractId);
        }
    }

    private void doSettle(Long contractId, ContractStatus result, VerdictSource source, Long verdictBy) {
        log.info("[settle] 开始结算 contractId={} result={} source={} verdictBy={}", contractId, result, source, verdictBy);
        BetContract betContract = contractMapper.selectByIdForUpdate(contractId);
        if (betContract == null) {
            log.warn("[settle] 合约不存在 contractId={}", contractId);
            return;
        }
        if (betContract.getStatus() != ContractStatus.VOTING){
            log.warn("[settle] 合约非 VOTING 状态，跳过结算 contractId={} 实际status={}", contractId, betContract.getStatus());
            return;
        }
        Long userId = betContract.getUserId();
        Integer deposit = betContract.getDeposit();
        SysUser before = sysUserMapper.selectById(userId);
        log.info("[settle] 合约 userId={} deposit={} 用户frozen={} balance={}", userId, deposit,
                before != null ? before.getFrozen() : null, before != null ? before.getBalance() : null);
        if(result == ContractStatus.SUCCESS){
            int rows=sysUserMapper.unfreezeDeposit(userId,deposit);
            if(rows==0){
                log.error("[settle] 解冻失败：冻结金额不足 contractId={} userId={} deposit={}", contractId, userId, deposit);
                throw new BizException("冻结金额不足，无法解冻，结算终止",409);
            }
        }else {
            int rows=sysUserMapper.deductDeposit(userId,deposit);
            if(rows==0){
                log.error("[settle] 扣款失败：冻结金额不足 contractId={} userId={} deposit={}", contractId, userId, deposit);
                throw new BizException("冻结金额不足，无法扣除，结算终止",409);
            }
        }

        SysUser user = sysUserMapper.selectById(userId);
        AccTransaction accTransaction = new AccTransaction();
        accTransaction.setUserId(userId);
        accTransaction.setContractId(contractId);
        accTransaction.setType(result == ContractStatus.SUCCESS ? TransactionType.UNFREEZE : TransactionType.DEDUCT);
        accTransaction.setAmount(deposit);
        accTransaction.setBalanceAfter(user.getBalance());
        accTransaction.setFrozenAfter(user.getFrozen());
        accTransaction.setRemark(result == ContractStatus.SUCCESS ? "履约成功解冻退还" : "违约扣除押金");
        accTransactionMapper.insert(accTransaction);

        // settle_result 存 Verdict 语义（SUCCESS/FAIL），与 ContractStatus（SUCCESS/FAILED）区分
        Verdict settleVerdict = result == ContractStatus.SUCCESS ? Verdict.SUCCESS : Verdict.FAIL;
        int rows = contractMapper.updateStatusWhenVoting(contractId, result.name(),
                settleVerdict.name(), source.name(), verdictBy);
        if (rows == 0){
            log.error("[settle] 更新合约状态影响行数为0 contractId={}", contractId);
            throw new BizException("合约状态已被修改，结算中止", 409);
        }
        log.info("[settle] 结算成功 contractId={} result={} settleVerdict={}", contractId, result, settleVerdict);

        //结算通知
        String resultLabel = (result == ContractStatus.SUCCESS) ? "已履约成功" : "已违约";
        String settledTitle = "「" + betContract.getTitle() + "」" + resultLabel;
        noticeService.sendNotification(userId, settledTitle, contractId, NotificationType.CONTRACT_SETTLED);
        List<BetContractWitness> witnesses = betContractWitnessMapper.selectList(
                new LambdaQueryWrapper<BetContractWitness>()
                        .eq(BetContractWitness::getContractId, contractId)
        );
        for (BetContractWitness w : witnesses) {
            noticeService.sendNotification(w.getUserId(), settledTitle, contractId, NotificationType.CONTRACT_SETTLED);
        }
    }

    @Override
    public void expireScan() {
        try {
            // DEBUG 阶段: 先查所有合约，看看数据库里到底有什么
            List<BetContract> all = contractMapper.selectList(null);
            log.info("[定时任务 DEBUG] 数据库总合约数: {}", all.size());
            LocalDateTime now = LocalDateTime.now();
            for (BetContract c : all) {
                boolean expired = c.getDeadline() != null && c.getDeadline().isBefore(now);
                log.info("[定时任务 DEBUG] id={} status={} deadline={} isDeleted={} 已过期={}",
                    c.getId(), c.getStatus(), c.getDeadline(), c.getIsDeleted(), expired);
            }

            // 原查询
            LambdaQueryWrapper<BetContract> queryWrapper = Wrappers.lambdaQuery();
            queryWrapper.eq(BetContract::getStatus,ContractStatus.ACTIVE);
            queryWrapper.lt(BetContract::getDeadline, now);
            queryWrapper.last("LIMIT 100");

            List<BetContract> betContractList = contractMapper.selectList(queryWrapper);
            log.info("[定时任务] expireScan 扫描到 {} 个已过期未裁决的合约", betContractList.size());
            for (BetContract betContract : betContractList) {
                log.info("[定时任务] 正在把合约 id={} title={} 从 ACTIVE → VOTING", betContract.getId(), betContract.getTitle());
                try {
                    expireOne(betContract);
                    log.info("[定时任务] expireOne 完成 id={}", betContract.getId());
                } catch (Exception e) {
                    log.error("[定时任务] expireOne 失败 id={}", betContract.getId(), e);
                }
            }
        } catch (Exception e) {
            log.error("[定时任务] expireScan 整体异常", e);
        }
    }

    private void expireOne(BetContract betContract) {
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
        transactionTemplate.executeWithoutResult(status -> {
            int rows = contractMapper.activeTOVoting(betContract.getId());
            if(rows ==0){
                return;
            }
            LambdaQueryWrapper<BetContractWitness> queryWrapper = Wrappers.lambdaQuery();
            queryWrapper.eq(BetContractWitness::getContractId,betContract.getId());
            List<BetContractWitness> witnessList = betContractWitnessMapper.selectList(queryWrapper);
            for (BetContractWitness betContractWitness : witnessList) {
                SysNotification sysNotification = new SysNotification();
                sysNotification.setType(NotificationType.VERDICT_REQUEST);
                sysNotification.setContractId(betContractWitness.getContractId());
                sysNotification.setUserId(betContractWitness.getUserId());
                sysNotification.setTitle("「" + betContract.getTitle() + "」已到期，请你裁决");
                sysNotificationMapper.insert(sysNotification);
            }
        });


    }

    @Override
    public void timeoutSettle() {
        LambdaQueryWrapper<BetContract> queryWrapper = Wrappers.lambdaQuery();
        queryWrapper.eq(BetContract::getStatus,ContractStatus.VOTING);
        List<BetContract> betContractList = contractMapper.selectList(queryWrapper);
        for (BetContract betContract : betContractList) {
            Duration duration = Duration.between(betContract.getDeadline(),LocalDateTime.now());
            if (duration.toHours()>24){
                // 无见证人的合约不自动超时结算，留给管理员兜底裁决
                if (betContractWitnessMapper.countByContractId(betContract.getId()) == 0) {
                    continue;
                }
                settle(betContract.getId(), ContractStatus.FAILED);
            }
        }
    }

    @Override
    public void viewCountFlush() {
        Map<Object,Object> counts = stringRedisTemplate.opsForHash().entries("square:view:counts");
        if (counts.isEmpty()){
            return;
        }
        for (Map.Entry<Object,Object> entry : counts.entrySet()){
            BetContract update = new BetContract();
            update.setId(Long.valueOf(entry.getKey().toString()));
            update.setViewCount(Integer.valueOf(entry.getValue().toString()));
            contractMapper.updateById(update);
        }
    }
}
