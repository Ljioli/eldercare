package com.eldercare.service;

import com.eldercare.dto.ChangePasswordDTO;
import com.eldercare.dto.LoginDTO;
import com.eldercare.dto.UpdateProfileDTO;
import com.eldercare.vo.LoginVO;
import com.eldercare.vo.UserVO;

/**
 * 认证与个人中心服务
 */
public interface AuthService {

    /**
     * 登录
     */
    LoginVO login(LoginDTO dto, String ip);

    /**
     * 获取当前登录用户信息
     */
    UserVO currentUser();

    /**
     * 修改密码（校验原密码）
     */
    void changePassword(ChangePasswordDTO dto);

    /**
     * 修改个人资料（姓名、手机号）
     */
    void updateProfile(UpdateProfileDTO dto);
}
