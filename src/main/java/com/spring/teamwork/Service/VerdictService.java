package com.spring.teamwork.Service;

import com.spring.teamwork.model.Enum.Verdict;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.VO.VerdictVO;


public interface VerdictService {
    /*裁决列表*/
    PageVO<VerdictVO.PendingItem> pagePending(Long userId, Integer page, Integer size);
    /*提交投票*/
    VerdictVO.VoteResponse submitVote(Long contractId, Verdict verdict, String comment, Long userId);
    /*查看结果*/
    VerdictVO.VoteResult getVoteResult(Long contractId, Long currentUserId);
    /*问题2：我的裁决记录（仅自己提交过裁决的合约）*/
    PageVO<VerdictVO.MyVerdictRecord> pageMyVerdicts(Long userId, Integer page, Integer size);
    /*问题1：管理员兜底裁决 - 无见证人的待裁决合约列表*/
    PageVO<VerdictVO.PendingItem> pageNoWitnessPending(Integer page, Integer size);
    /*问题1：管理员兜底裁决 - 对无见证人合约做裁决并结算*/
    VerdictVO.VoteResponse adminVerdict(Long contractId, Verdict verdict, String comment, Long adminId);
}
