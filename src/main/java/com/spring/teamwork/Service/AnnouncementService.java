package com.spring.teamwork.Service;

import com.spring.teamwork.model.DTO.AnnouncementRequest;
import com.spring.teamwork.model.Enum.AnnouncementStatus;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.VO.AnnouncementVO;

/** 平台公告 */
public interface AnnouncementService {

    /** C 端：已发布公告分页 */
    PageVO<AnnouncementVO.Item> pagePublic(Integer page, Integer size);

    /** C 端：已发布公告详情 */
    AnnouncementVO.Detail getPublic(Long id);

    /** 管理端：全量公告分页（含草稿/下线） */
    PageVO<AnnouncementVO.AdminItem> pageAdmin(Integer page, Integer size, AnnouncementStatus status);

    AnnouncementVO.AdminItem create(Long adminId, AnnouncementRequest req);

    AnnouncementVO.AdminItem update(Long id, AnnouncementRequest req, Long adminId);

    void publish(Long id, Long adminId);

    void offline(Long id, Long adminId);

    void delete(Long id, Long adminId);
}
