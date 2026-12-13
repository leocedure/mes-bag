package com.example.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.common.Result;
import com.example.demo.dto.ScheduleSubmitDTO;
import com.example.demo.pojo.ProductionResource;
import com.example.demo.pojo.ScheduleTask;
import com.example.demo.pojo.WorkOrderProcess;
import com.example.demo.service.ScheduleModuleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ScheduleModuleController {

    @Autowired
    private ScheduleModuleService scheduleModuleService;

    @GetMapping("/process/page")
    public Result<IPage<WorkOrderProcess>> pageProcess(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String workOrderNo) {
        return Result.ok(scheduleModuleService.pageProcess(pageNum, pageSize, workOrderNo));
    }

    @PostMapping("/process")
    public Result<Void> createProcess(@Valid @RequestBody WorkOrderProcess process) {
        scheduleModuleService.createProcess(process);
        return Result.ok();
    }

    @PutMapping("/process/{id}")
    public Result<Void> updateProcess(@PathVariable Long id, @Valid @RequestBody WorkOrderProcess process) {
        scheduleModuleService.updateProcess(id, process);
        return Result.ok();
    }

    @DeleteMapping("/process/{id}")
    public Result<Void> deleteProcess(@PathVariable Long id) {
        scheduleModuleService.deleteProcess(id);
        return Result.ok();
    }

    @GetMapping("/resource/page")
    public Result<IPage<ProductionResource>> pageResource(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String resourceType) {
        return Result.ok(scheduleModuleService.pageResource(pageNum, pageSize, resourceType));
    }

    @PostMapping("/resource")
    public Result<Void> createResource(@Valid @RequestBody ProductionResource resource) {
        scheduleModuleService.createResource(resource);
        return Result.ok();
    }

    @PutMapping("/resource/{id}")
    public Result<Void> updateResource(@PathVariable Long id, @Valid @RequestBody ProductionResource resource) {
        scheduleModuleService.updateResource(id, resource);
        return Result.ok();
    }

    @DeleteMapping("/resource/{id}")
    public Result<Void> deleteResource(@PathVariable Long id) {
        scheduleModuleService.deleteResource(id);
        return Result.ok();
    }

    @PostMapping("/schedule/submit")
    public Result<ScheduleTask> submit(@Valid @RequestBody ScheduleSubmitDTO dto) {
        return Result.ok(scheduleModuleService.submitTask(dto));
    }

    @GetMapping("/schedule/{taskNo}")
    public Result<ScheduleTask> getTask(@PathVariable String taskNo) {
        return Result.ok(scheduleModuleService.getTaskByNo(taskNo));
    }
}
