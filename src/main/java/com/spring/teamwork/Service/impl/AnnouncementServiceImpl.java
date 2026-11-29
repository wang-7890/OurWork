package com.spring.teamwork.Service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spring.teamwork.Exception.common.BizException;
import com.spring.teamwork.Mapper.AnnouncementMapper;
import com.spring.teamwork.Mapper.SysUserMapper;
import com.spring.teamwork.Service.AdminAuditService;
import com.spring.teamwork.Service.AnnouncementService;
import com.spring.teamwork.common.AdminOperation;
import com.spring.teamwork.model.DTO.AnnouncementRequest;
import com.spring.teamwork.model.Entity.Announcement;
import com.spring.teamwork.model.Entity.SysUser;
import com.spring.teamwork.model.Enum.AnnouncementStatus;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.VO.AnnouncementVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementMapper announcementMapper;
    private final SysUserMapper sysUserMapper;
    private final AdminAuditService adminAuditService;

    @Override
    public PageVO<AnnouncementVO.Item> pagePublic(Integer page, Integer size) {
        LambdaQueryWrapper<Announcement> qw = new LambdaQueryWrapper<>();
        qw.eq(Announcement::getStatus, AnnouncementStatus.PUBLISHED)
                .orderByDesc(Announcement::getPublishedAt);
        Page<Announcement> p = announcementMapper.selectPage(new Page<>(page, size), qw);

        List<AnnouncementVO.Item> records = new ArrayList<>();
        for (Announcement a : p.getRecords()) {
            records.add(AnnouncementVO.Item.builder()
                    .id(a.getId()).title(a.getTitle()).publishedAt(a.getPublishedAt()).build());
        }
        return new PageVO<>(p.getTotal(), p.getCurrent(), p.getSize(), records);
    }

    @Override
    public AnnouncementVO.Detail getPublic(Long id) {
        Announcement a = announcementMapper.selectById(id);
        if (a == null || a.getStatus() != AnnouncementStatus.PUBLISHED) {
            throw new BizException("公告不存在或未发布", 404);
        }
        return AnnouncementVO.Detail.builder()
                .id(a.getId()).title(a.getTitle()).content(a.getContent())
                .publishedAt(a.getPublishedAt()).createdAt(a.getCreatedAt())
                .build();
    }

    @Override
    public PageVO<AnnouncementVO.AdminItem> pageAdmin(Integer page, Integer size, AnnouncementStatus status) {
        LambdaQueryWrapper<Announcement> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(Announcement::getStatus, status);
        }
        qw.orderByDesc(Announcement::getCreatedAt);
        Page<Announcement> p = announcementMapper.selectPage(new Page<>(page, size), qw);

        List<AnnouncementVO.AdminItem> records = new ArrayList<>();
        for (Announcement a : p.getRecords()) {
            String publisherNickname = null;
            if (a.getPublisherId() != null) {
                SysUser pub = sysUserMapper.selectById(a.getPublisherId());
                publisherNickname = pub != null ? pub.getNickname() : null;
            }
            records.add(AnnouncementVO.AdminItem.builder()
                    .id(a.getId()).title(a.getTitle()).status(a.getStatus())
                    .publisherId(a.getPublisherId()).publisherNickname(publisherNickname)
                    .publishedAt(a.getPublishedAt()).offlineAt(a.getOfflineAt())
                    .createdAt(a.getCreatedAt()).updatedAt(a.getUpdatedAt())
                    .build());
        }
        return new PageVO<>(p.getTotal(), p.getCurrent(), p.getSize(), records);
    }

    @Override
    public AnnouncementVO.AdminItem create(Long adminId, AnnouncementRequest req) {
        Announcement a = new Announcement();
        a.setTitle(req.getTitle().trim());
        a.setContent(req.getContent());
        a.setStatus(AnnouncementStatus.DRAFT);
        a.setPublisherId(adminId);
        announcementMapper.insert(a);
        return toAdminItem(a);
    }

    @Override
    public AnnouncementVO.AdminItem update(Long id, AnnouncementRequest req, Long adminId) {
        Announcement a = require(id);
        if (a.getStatus() == AnnouncementStatus.PUBLISHED) {
            throw new BizException("已发布的公告不可编辑，请先下线", 409);
        }
        a.setTitle(req.getTitle().trim());
        a.setContent(req.getContent());
        announcementMapper.updateById(a);
        return toAdminItem(a);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long id, Long adminId) {
        Announcement a = require(id);
        a.setStatus(AnnouncementStatus.PUBLISHED);
        a.setPublisherId(adminId);
        a.setPublishedAt(LocalDateTime.now());
        a.setOfflineAt(null);
        announcementMapper.updateById(a);
        adminAuditService.log(adminId, AdminOperation.ANNOUNCEMENT_PUBLISH, "ANNOUNCEMENT", id, "发布公告 " + a.getTitle());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offline(Long id, Long adminId) {
        Announcement a = require(id);
        if (a.getStatus() != AnnouncementStatus.PUBLISHED) {
            throw new BizException("仅已发布的公告可下线", 409);
        }
        a.setStatus(AnnouncementStatus.OFFLINE);
        a.setOfflineAt(LocalDateTime.now());
        announcementMapper.updateById(a);
        adminAuditService.log(adminId, AdminOperation.ANNOUNCEMENT_OFFLINE, "ANNOUNCEMENT", id, "下线公告 " + a.getTitle());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long adminId) {
        Announcement a = require(id);
        announcementMapper.deleteById(id);
        adminAuditService.log(adminId, AdminOperation.ANNOUNCEMENT_DELETE, "ANNOUNCEMENT", id, "删除公告 " + a.getTitle());
    }

    private Announcement require(Long id) {
        Announcement a = announcementMapper.selectById(id);
        if (a == null) {
            throw new BizException("公告不存在", 404);
        }
        return a;
    }

    private AnnouncementVO.AdminItem toAdminItem(Announcement a) {
        return AnnouncementVO.AdminItem.builder()
                .id(a.getId()).title(a.getTitle()).status(a.getStatus())
                .publisherId(a.getPublisherId()).publishedAt(a.getPublishedAt())
                .offlineAt(a.getOfflineAt()).createdAt(a.getCreatedAt()).updatedAt(a.getUpdatedAt())
                .build();
    }
}
