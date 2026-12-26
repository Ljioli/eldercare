package com.eldercare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.eldercare.common.BusinessException;
import com.eldercare.common.ResultCode;
import com.eldercare.common.RoleConstants;
import com.eldercare.common.UserContext;
import com.eldercare.dto.ChangePasswordDTO;
import com.eldercare.dto.LoginDTO;
import com.eldercare.dto.UpdateProfileDTO;
import com.eldercare.entity.SysUser;
import com.eldercare.mapper.SysUserMapper;
import com.eldercare.service.AuthService;
import com.eldercare.service.OperationLogService;
import com.eldercare.util.JwtUtil;
import com.eldercare.vo.LoginVO;
import com.eldercare.vo.UserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 认证与个人中心服务实现
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final JwtUtil jwtUtil;
    private final OperationLogService operationLogService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthServiceImpl(SysUserMapper sysUserMapper,
                           JwtUtil jwtUtil,
                           OperationLogService operationLogService) {
        this.sysUserMapper = sysUserMapper;
        this.jwtUtil = jwtUtil;
        this.operationLogService = operationLogService;
    }

    @Override
    public LoginVO login(LoginDTO dto, String ip) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        // 账号不存在 / 密码错误，返回统一的明确错误，不泄露具体哪一项
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            operationLogService.record(null, dto.getUsername(), "认证",
                    "登录失败", "POST /auth/login", "username=" + dto.getUsername(), ip, 0);
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }
        // 账号被禁用
        if (user.getStatus() == null || user.getStatus() != 1) {
            operationLogService.record(user.getId(), user.getUsername(), "认证",
                    "登录失败（账号被禁用）", "POST /auth/login", "username=" + dto.getUsername(), ip, 0);
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "账号已被禁用，请联系管理员");
        }

        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        sysUserMapper.updateById(user);

        // 生成 token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), String.valueOf(user.getRole()));

        // 记录登录成功日志（不含密码）
        operationLogService.record(user.getId(), user.getUsername(), "认证",
                "登录成功", "POST /auth/login", "username=" + dto.getUsername(), ip, 1);

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setRoleName(RoleConstants.roleName(user.getRole()));
        return vo;
    }

    @Override
    public UserVO currentUser() {
        Long userId = UserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return toVO(user);
    }

    @Override
    public void changePassword(ChangePasswordDTO dto) {
        Long userId = UserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        // 校验原密码
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        sysUserMapper.updateById(user);
    }

    @Override
    public void updateProfile(UpdateProfileDTO dto) {
        Long userId = UserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        sysUserMapper.updateById(user);
    }

    private UserVO toVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setRole(user.getRole());
        vo.setRoleName(RoleConstants.roleName(user.getRole()));
        vo.setStatus(user.getStatus());
        return vo;
    }
}
