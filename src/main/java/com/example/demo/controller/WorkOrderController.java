package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.common.Result;
import com.example.demo.exception.BusinessException;
import com.example.demo.pojo.WorkOrder;
import com.example.demo.service.ScheduleModuleService;
import com.example.demo.service.WorkOrderPageService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/workorder")
public class WorkOrderController {

    @Autowired
    private WorkOrderPageService workOrderPageService;
    @Autowired
    private ScheduleModuleService scheduleModuleService;

    @GetMapping("/page")
    public Result<IPage<WorkOrder>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String workOrderNo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer maxPriority) {
        return Result.ok(workOrderPageService.pageQuery(pageNum, pageSize, workOrderNo, status, maxPriority));
    }

    @GetMapping("/{id}")
    public Result<WorkOrder> getById(@PathVariable Long id) {
        WorkOrder order = workOrderPageService.getById(id);
        if (order == null) {
            throw new BusinessException(404, "工单不存在，id = " + id);
        }
        return Result.ok(order);
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody WorkOrder order) {
        scheduleModuleService.createWorkOrder(order);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody WorkOrder order) {
        scheduleModuleService.updateWorkOrder(id, order);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        scheduleModuleService.deleteWorkOrder(id);
        return Result.ok();
    }
}