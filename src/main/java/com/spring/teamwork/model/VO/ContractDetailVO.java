package com.spring.teamwork.model.VO;

import com.spring.teamwork.model.Enum.ContractCategory;
import com.spring.teamwork.model.Enum.ContractStatus;
import com.spring.teamwork.model.Enum.Verdict;
import com.spring.teamwork.model.Enum.VerdictSource;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/** 合约详情 VO（3.3） */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractDetailVO {
    private Long contractId;
    private String title;

    /** 验收标准（接口文档 3.3：对应 BetContract.description） */
    private String acceptCriteria;

    private ContractCategory category;
    private ContractStatus status;
    private Integer deposit;
    private LocalDateTime deadline;
    private LocalDateTime createdAt;
    private LocalDateTime settledAt;
    private Verdict settleResult;
    private Integer viewCount;

    /** 裁决来源：WITNESS（见证人投票）/ ADMIN（管理员兜底） */
    private VerdictSource verdictSource;

    /** 裁决人 ID：管理员兜底时记录管理员 ID，见证人裁决为 null */
    private Long verdictBy;

    /** 创建者（嵌套） */
    private OwnerVO owner;

    /** 见证人列表 */
    private List<WitnessVO> witnesses;

    /** 履约凭证（嵌套） */
    private ProofVO proof;

    /** 投票摘要 */
    private VoteSummaryVO voteSummary;

    /** 当前用户的投票（未投为 null） */
    private String myVote;

    /** 投票明细（仅合约完结后前端才展示，由 /contracts/{id}/votes 接口返回） */
    private List<VoteDetailVO> voteDetails;

    // ---------- 内部类 ----------

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class OwnerVO {
        private Long userId;
        private String nickname;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class WitnessVO {
        private Long userId;
        private String nickname;
        private Verdict vote;
        private LocalDateTime votedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ProofVO {
        private String content;
        private List<String> images;
        private LocalDateTime submittedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class VoteSummaryVO {
        private Integer success;
        private Integer fail;
        private Integer total;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class VoteDetailVO {
        private String nickname;
        private Verdict verdict;
        private String comment;
        private LocalDateTime votedAt;
    }
}
