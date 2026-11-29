package com.spring.teamwork.model.VO;

import com.spring.teamwork.model.Enum.AnnouncementStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 平台公告 VO */
public class AnnouncementVO {

    /** C 端公告列表项（仅已发布） */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Item {
        private Long id;
        private String title;
        private LocalDateTime publishedAt;
    }

    /** C 端公告详情 */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Detail {
        private Long id;
        private String title;
        private String content;
        private LocalDateTime publishedAt;
        private LocalDateTime createdAt;
    }

    /** 管理端公告列表项（含草稿/下线） */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdminItem {
        private Long id;
        private String title;
        private AnnouncementStatus status;
        private Long publisherId;
        private String publisherNickname;
        private LocalDateTime publishedAt;
        private LocalDateTime offlineAt;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
