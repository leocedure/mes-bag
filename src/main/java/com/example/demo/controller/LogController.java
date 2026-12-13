package com.example.demo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.Result;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.ApiAccessLogMapper;
import com.example.demo.mapper.SysOperationLogMapper;
import com.example.demo.pojo.ApiAccessLog;
import com.example.demo.pojo.SysOperationLog;
import com.example.demo.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/log")
public class LogController {

    @Autowired
    private ApiAccessLogMapper accessLogMapper;

    @Autowired
    private SysOperationLogMapper operationLogMapper;

    @Autowired
    private OperationLogService operationLogService;

    /** 接口访问日志，可按 URI 过滤 */
    @GetMapping("/access")
    public Result<List<ApiAccessLog>> accessList(@RequestParam(required = false) String requestUri) {
        LambdaQueryWrapper<ApiAccessLog> wrapper = new LambdaQueryWrapper<>();
        if (requestUri != null && !requestUri.isBlank()) {
            wrapper.like(ApiAccessLog::getRequestUri, requestUri.trim());
        }
        wrapper.orderByDesc(ApiAccessLog::getId);
        return Result.ok(accessLogMapper.selectList(wrapper));
    }

    /** 安全操作日志，可按级别过滤 */
    @GetMapping("/operation")
    public Result<List<SysOperationLog>> operationList(@RequestParam(required = false) String logLevel) {
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();
        if (logLevel != null && !logLevel.isBlank()) {
            wrapper.eq(SysOperationLog::getLogLevel, logLevel.trim().toUpperCase());
        }
        wrapper.orderByDesc(SysOperationLog::getId);
        return Result.ok(operationLogMapper.selectList(wrapper));
    }

    /** 按指定级别写入日志，用于演示 DEBUG/FATAL 等五级日志 */
    @GetMapping("/emit")
    public Result<String> emit(@RequestParam String logLevel,
                               @RequestParam String operation,
                               @RequestParam(required = false) String detail) {
        String level = logLevel.trim().toUpperCase();
        if (!OperationLogService.VALID_LEVELS.contains(level)) {
            throw new BusinessException(400, "日志级别非法，仅支持 DEBUG/INFO/WARN/ERROR/FATAL");
        }
        operationLogService.log(level, operation, "管理员", null, detail);
        return Result.ok("已写入 " + level + " 日志");
    }
}
