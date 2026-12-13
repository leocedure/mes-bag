package com.example.demo.service;

import com.example.demo.mapper.SysOperationLogMapper;
import com.example.demo.pojo.SysOperationLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class OperationLogService {

    public static final Set<String> VALID_LEVELS = Set.of("DEBUG", "INFO", "WARN", "ERROR", "FATAL");

    @Autowired
    private SysOperationLogMapper operationLogMapper;

    /** 写入一条安全操作日志 */
    public void log(String level, String operation, String operator, String requestUri, String detail) {
        SysOperationLog log = new SysOperationLog();
        log.setLogLevel(level);
        log.setOperation(operation);
        log.setOperator(operator);
        log.setRequestUri(requestUri);
        log.setDetail(truncate(detail, 500));
        operationLogMapper.insert(log);
    }

    public void debug(String operation, String operator, String requestUri, String detail) {
        log("DEBUG", operation, operator, requestUri, detail);
    }

    public void info(String operation, String operator, String requestUri, String detail) {
        log("INFO", operation, operator, requestUri, detail);
    }

    public void warn(String operation, String operator, String requestUri, String detail) {
        log("WARN", operation, operator, requestUri, detail);
    }

    public void error(String operation, String operator, String requestUri, String detail) {
        log("ERROR", operation, operator, requestUri, detail);
    }

    public void fatal(String operation, String operator, String requestUri, String detail) {
        log("FATAL", operation, operator, requestUri, detail);
    }

    private String truncate(String text, int max) {
        if (text == null) {
            return null;
        }
        return text.length() <= max ? text : text.substring(0, max);
    }
}
