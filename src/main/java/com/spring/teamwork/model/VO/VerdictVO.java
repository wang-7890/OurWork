package com.spring.teamwork.model.VO;

import com.spring.teamwork.model.Enum.ContractStatus;
import com.spring.teamwork.model.Enum.Verdict;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 裁决模块全部 VO 聚合文件（接口文档 4.1 / 4.2 / 4.3）。
 */
public class VerdictVO {

    // 待裁决列表项（4.1）
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PendingItem {
        private Long contractId;
        private String title;
        private Integer deposit;
        private LocalDateTime deadline;

        /** 进入 VOTING 状态的时间 */
        private LocalDateTime votingStartedAt;

        private OwnerVO owner;

        /** 创建者是否已提交履约凭证 */
        private Boolean proofSubmitted;

        /** 凭证文字（proofSubmitted=true 时才有值） */
        private String proofText;

        /** 凭证提交时间 */
        private LocalDateTime submittedAt;

        /** 当前计票摘要 */
        private VoteSummaryVO voteSummary;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class OwnerVO {
            private Long userId;
            private String nickname;
        }
    }

    // 投票响应（4.2）
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VoteResponse {
        private Boolean voted;
        private VoteCount currentVotes;
        private Boolean settled;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class VoteCount {
            private Integer success;
            private Integer fail;
            private Integer total;
        }
    }

    // 投票结果（4.3）
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VoteResult {
        private Integer success;
        private Integer fail;
        private Integer total;
        private Verdict result;
        private List<VoteDetail> detail;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class VoteDetail {
            private Long userId;
            private String nickname;
            private Verdict verdict;
            private String comment;
            private LocalDateTime votedAt;
        }
    }

    /** 计票摘要（PendingItem / VoteDetail 复用） */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VoteSummaryVO {
        private Integer success;
        private Integer fail;
        private Integer total;
    }

    /** 本人某合约投的那一票（问题2：个人裁决记录里的"我的裁决"） */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MyVerdictVote {
        private Verdict verdict;
        private String comment;
        private LocalDateTime votedAt;
    }

    /** 个人裁决记录项（问题2：我提交过裁决的合约） */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MyVerdictRecord {
        private Long contractId;
        private String title;
        private String category;
        private Integer deposit;
        private LocalDateTime deadline;
        /** 合约创建者昵称 */
        private String ownerNickname;
        /** 合约当前状态 */
        private ContractStatus status;
        /** 我的裁决结果 */
        private MyVerdictVote myVote;
    }
}
