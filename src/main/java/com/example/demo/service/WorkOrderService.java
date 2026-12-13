package com.example.demo.service;

import com.example.demo.device.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class WorkOrderService {

    // Spring自动把所有DeviceService实现注入Map，key就是@Service("xxx")里的名字
    @Autowired
    private Map<String, DeviceService> deviceMap;

    public String executeOrder(String workOrderId, String deviceType) {
        // 运行时根据参数动态取对应设备
        DeviceService device = deviceMap.get(deviceType);
        if (device == null) {
            return "错误：找不到设备类型 " + deviceType;
        }
        return device.process(workOrderId);
    }
}
