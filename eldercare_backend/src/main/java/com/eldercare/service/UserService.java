package com.eldercare.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eldercare.dto.ResetPasswordDTO;
import com.eldercare.dto.UserCreateDTO;
import com.eldercare.dto.UserUpdateDTO;
import com.eldercare.vo.UserVO;

/**
 * 管理员用户管理服务（家属/护工账号）
 */
public interface UserService {

    /**
     * 分页查询家属/护工账号列表（按角色、关键词筛选）
     */
    Page<UserVO> pageUsers(long page, long size, Integer role, String keyword);

    /**
     * 新增家属/护工账号
     */
    void create(UserCreateDTO dto);

    /**
     * 编辑用户（姓名、手机号）
     */
    void update(Long id, UserUpdateDTO dto);

    /**
     * 禁用/启用账号
     */
    void updateStatus(Long id, Integer status);

    /**
     * 重置密码
     */
    void resetPassword(Long id, ResetPasswordDTO dto);
}
