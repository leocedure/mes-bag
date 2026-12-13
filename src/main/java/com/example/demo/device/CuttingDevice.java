package com.example.demo.device;

import org.springframework.stereotype.Service;

@Service("cutting")
public class CuttingDevice implements DeviceService {
    @Override
    public String process(String workOrderId) {
        return "【裁断机】正在处理工单：" + workOrderId;
    }
    @Override
    public String getDeviceName() {
        return "裁断机";
    }
}
