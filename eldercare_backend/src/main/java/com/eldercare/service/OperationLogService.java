package com.eldercare.service;

import com.eldercare.entity.SysOperationLog;
import com.eldercare.mapper.SysOperationLogMapper;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务
 * <p>注意：不记录明文密码。调用方传入的 params 已做脱敏。</p>
 */
@Service
public class OperationLogService {

    private final SysOperationLogMapper sysOperationLogMapper;

    public OperationLogService(SysOperationLogMapper sysOperationLogMapper) {
        this.sysOperationLogMapper = sysOperationLogMapper;
    }

    /**
     * 记录一条操作日志
     *
     * @param userId    操作人ID（可为空，如登录失败）
     * @param username  操作人账号
     * @param module    模块
     * @param operation 操作描述
     * @param method    请求方法
     * @param params    请求参数（已脱敏，不含密码）
     * @param ip        IP
     * @param status    0-失败 1-成功
     */
    public void record(Long userId, String username, String module, String operation,
                       String method, String params, String ip, int status) {
        SysOperationLog log = new SysOperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setModule(module);
        log.setOperation(operation);
        log.setMethod(method);
        log.setParams(params);
        log.setIp(ip);
        log.setStatus(status);
        log.setCostTime(0L);
        sysOperationLogMapper.insert(log);
    }
}
