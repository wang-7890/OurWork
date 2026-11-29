package com.spring.teamwork.model.VO;

import com.spring.teamwork.model.Enum.ContractCategory;
import com.spring.teamwork.model.Enum.ContractStatus;
import com.spring.teamwork.model.Enum.Verdict;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/** 详情 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractDetailVO {
    private Long contractId;
    private String title;
    private String description;
    private ContractCategory category;
    private ContractStatus status;
    private Integer deposit;
    private LocalDateTime deadline;
    private LocalDateTime createdAt;
    private LocalDateTime settledAt;
    private Verdict settleResult;
    private OwnerVO owner;

    /** 创建者昵称（平铺冗余，前端卡片组件统一读此字段；与 owner.nickname 同值） */
    private String ownerNickname;
    private List<WitnessVO> witnesses;
    private ProofVO proof;

    /** 凭证平铺字段（前端详情页模板读这四个字段；与 proof 内字段同值冗余） */
    private Boolean proofSubmitted;

    private String proofText;

    private LocalDateTime submittedAt;

    private List<String> proofImages;

    /** 验收标准平铺别名（与 description 同值，前端详情页读此字段） */
    private String acceptCriteria;

    /** 当前登录用户对此合约的投票（未投为 null，前端据此显隐"去投票"按钮） */
    private Verdict myVote;

    /** 投票统计与明细（与 4.3 接口同数据，前端投票结果卡片直接读平铺字段） */
    private VoteSummary voteSummary;

    private List<VoteDetailItem> voteDetails;
    private Integer viewCount;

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

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VoteSummary {
        private Integer success;
        private Integer fail;
        private Integer total;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VoteDetailItem {
        private String nickname;
        private Verdict verdict;
        private String comment;
        private LocalDateTime votedAt;
    }
}
