package com.spring.teamwork.model.VO;

import com.spring.teamwork.model.Enum.TicketStatus;
import com.spring.teamwork.model.Enum.Verdict;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 争议仲裁工单 VO */
public class DisputeVO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private Long id;
        private Long contractId;
        private String contractTitle;
        private Long applicantId;
        private String applicantNickname;
        private String title;
        private TicketStatus status;
        private Verdict result;
        private Long handledBy;
        private String handlerNickname;
        private LocalDateTime handledAt;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Detail {
        private Long id;
        private Long contractId;
        private String contractTitle;
        private Long applicantId;
        private String applicantNickname;
        private String title;
        private String description;
        private TicketStatus status;
        private Verdict result;
        private String resultNote;
        private Long handledBy;
        private String handlerNickname;
        private LocalDateTime handledAt;
        private LocalDateTime createdAt;
    }
}
