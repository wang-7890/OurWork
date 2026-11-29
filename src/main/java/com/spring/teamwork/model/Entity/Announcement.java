package com.spring.teamwork.model.Entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.spring.teamwork.model.Enum.AnnouncementStatus;
import lombok.Data;

import java.time.LocalDateTime;

/** 平台公告 */
@Data
@TableName("sys_announcement")
public class Announcement extends BaseEntity {

    private String title;

    private String content;

    private AnnouncementStatus status;

    private Long publisherId;

    private LocalDateTime publishedAt;

    private LocalDateTime offlineAt;

    @TableLogic
    private Integer isDeleted;
}
