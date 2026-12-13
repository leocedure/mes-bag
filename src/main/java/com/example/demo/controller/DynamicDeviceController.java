package com.example.demo.controller;

import com.example.demo.service.WorkOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DynamicDeviceController {

    @Autowired
    private WorkOrderService workOrderService;

    @GetMapping("/workorder/execute")
    public String execute(@RequestParam String orderId, @RequestParam String device) {
        return workOrderService.executeOrder(orderId, device);
    }
}
