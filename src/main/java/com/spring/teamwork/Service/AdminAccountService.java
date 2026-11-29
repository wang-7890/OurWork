package com.spring.teamwork.Service;

import com.spring.teamwork.model.Enum.Role;
import com.spring.teamwork.model.Enum.UserStatus;
import com.spring.teamwork.model.PageVO;
import com.spring.teamwork.model.VO.AdminUserVO;

/** 管理员：用户/管理员账号管理 */
public interface AdminAccountService {

    PageVO<AdminUserVO.Item> pageUsers(Integer page, Integer size, String keyword, Role role, UserStatus status);

    void ban(Long userId, Long adminId);

    void unban(Long userId, Long adminId);

    void promote(Long userId, Long adminId);

    void demote(Long userId, Long adminId);
}
