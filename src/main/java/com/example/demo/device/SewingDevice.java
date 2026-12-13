package com.example.demo.device;

import org.springframework.stereotype.Service;

@Service("sewing")
public class SewingDevice implements DeviceService {
    @Override
    public String process(String workOrderId) {
        return "【缝纫机】正在处理工单：" + workOrderId;
    }
    @Override
    public String getDeviceName() {
        return "缝纫机";
    }
}
