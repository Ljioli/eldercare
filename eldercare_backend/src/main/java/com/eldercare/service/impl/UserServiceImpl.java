package com.eldercare.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.eldercare.common.BusinessException;
import com.eldercare.common.RoleConstants;
import com.eldercare.common.UserContext;
import com.eldercare.dto.ResetPasswordDTO;
import com.eldercare.dto.UserCreateDTO;
import com.eldercare.dto.UserUpdateDTO;
import com.eldercare.entity.SysUser;
import com.eldercare.mapper.SysUserMapper;
import com.eldercare.service.OperationLogService;
import com.eldercare.service.UserService;
import com.eldercare.vo.UserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 管理员用户管理服务实现（仅管理家属/护工账号）
 */
@Service
public class UserServiceImpl implements UserService {

    private final SysUserMapper sysUserMapper;
    private final OperationLogService operationLogService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserServiceImpl(SysUserMapper sysUserMapper, OperationLogService operationLogService) {
        this.sysUserMapper = sysUserMapper;
        this.operationLogService = operationLogService;
    }

    @Override
    public Page<UserVO> pageUsers(long page, long size, Integer role, String keyword) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        // 只查家属和护工
        wrapper.in(SysUser::getRole, RoleConstants.FAMILY, RoleConstants.CAREGIVER);
        if (role != null) {
            wrapper.eq(SysUser::getRole, role);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealName, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> pageResult = sysUserMapper.selectPage(new Page<>(page, size), wrapper);
        Page<UserVO> voPage = new Page<>(page, size, pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream().map(this::toVO).toList());
        return voPage;
    }

    @Override
    public void create(UserCreateDTO dto) {
        // 只能创建家属或护工
        if (dto.getRole() == null
                || (dto.getRole() != RoleConstants.FAMILY && dto.getRole() != RoleConstants.CAREGIVER)) {
            throw new BusinessException("只能创建家属或护工账号");
        }
        // 账号唯一性校验
        Long exists = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (exists != null && exists > 0) {
            throw new BusinessException("账号已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole());
        user.setStatus(1);
        sysUserMapper.insert(user);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "用户管理",
                "新增" + RoleConstants.roleName(dto.getRole()) + "账号：" + dto.getUsername(),
                "POST /user", "username=" + dto.getUsername(), null, 1);
    }

    @Override
    public void update(Long id, UserUpdateDTO dto) {
        SysUser user = requireEditableUser(id);
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        sysUserMapper.updateById(user);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "用户管理",
                "编辑账号：" + user.getUsername(), "PUT /user/" + id, "id=" + id, null, 1);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态参数不合法");
        }
        SysUser user = requireEditableUser(id);
        // 管理员不能禁用自己
        if (UserContext.getUserId() != null && UserContext.getUserId().equals(id)) {
            throw new BusinessException("不能禁用自己");
        }
        user.setStatus(status);
        sysUserMapper.updateById(user);

        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "用户管理",
                (status == 1 ? "启用" : "禁用") + "账号：" + user.getUsername(),
                "PUT /user/" + id + "/status", "id=" + id + ",status=" + status, null, 1);
    }

    @Override
    public void resetPassword(Long id, ResetPasswordDTO dto) {
        SysUser user = requireEditableUser(id);
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        sysUserMapper.updateById(user);

        // 日志不记录明文密码
        operationLogService.record(UserContext.getUserId(), UserContext.getUsername(), "用户管理",
                "重置账号密码：" + user.getUsername(), "PUT /user/" + id + "/password", "id=" + id, null, 1);
    }

    /**
     * 校验目标用户存在且是家属/护工（管理员不能作为被管理对象）
     */
    private SysUser requireEditableUser(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getRole() != null && user.getRole() == RoleConstants.ADMIN) {
            throw new BusinessException("不能操作管理员账号");
        }
        return user;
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
