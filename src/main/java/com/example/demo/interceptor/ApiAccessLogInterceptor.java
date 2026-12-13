package com.example.demo.interceptor;

import com.example.demo.mapper.ApiAccessLogMapper;
import com.example.demo.pojo.ApiAccessLog;
import com.example.demo.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class ApiAccessLogInterceptor implements HandlerInterceptor {

    private static final String START_TIME_ATTR = "apiStartTime";

    @Autowired
    private ApiAccessLogMapper accessLogMapper;

    @Autowired
    private OperationLogService operationLogService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME_ATTR, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        Object startObj = request.getAttribute(START_TIME_ATTR);
        long cost = startObj == null ? 0L : System.currentTimeMillis() - (Long) startObj;

        String uri = request.getRequestURI();
        String method = request.getMethod();
        int status = response.getStatus();

        // 1. 接口访问与响应时间日志
        ApiAccessLog accessLog = new ApiAccessLog();
        accessLog.setRequestUri(uri);
        accessLog.setHttpMethod(method);
        accessLog.setCostMs(cost);
        accessLog.setHttpStatus(status);
        accessLogMapper.insert(accessLog);

        // 2. 安全操作日志，按响应状态定级
        String level;
        if (status >= 500 || ex != null) {
            level = "ERROR";
        } else if (status >= 400) {
            level = "WARN";
        } else {
            level = "INFO";
        }
        String detail = method + " " + uri + "，响应状态=" + status + "，耗时=" + cost + "ms";
        operationLogService.log(level, "接口访问", "系统", uri, detail);
    }
}
