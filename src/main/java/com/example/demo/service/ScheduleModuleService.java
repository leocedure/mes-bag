package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.dto.ScheduleSubmitDTO;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.ProductionResourceMapper;
import com.example.demo.mapper.ScheduleTaskMapper;
import com.example.demo.mapper.WorkOrderMapper;
import com.example.demo.mapper.WorkOrderProcessMapper;
import com.example.demo.pojo.ProductionResource;
import com.example.demo.pojo.ScheduleTask;
import com.example.demo.pojo.WorkOrder;
import com.example.demo.pojo.WorkOrderProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ScheduleModuleService {

    @Autowired
    private WorkOrderMapper workOrderMapper;
    @Autowired
    private WorkOrderProcessMapper processMapper;
    @Autowired
    private ProductionResourceMapper resourceMapper;
    @Autowired
    private ScheduleTaskMapper taskMapper;

    // ===== 工单 =====
    public void createWorkOrder(WorkOrder order) {
        Long dup = workOrderMapper.selectCount(
                new LambdaQueryWrapper<WorkOrder>().eq(WorkOrder::getWorkOrderNo, order.getWorkOrderNo()));
        if (dup != null && dup > 0) {
            throw new BusinessException(409, "工单号已存在：" + order.getWorkOrderNo());
        }
        workOrderMapper.insert(order);
    }

    public void updateWorkOrder(Long id, WorkOrder order) {
        if (workOrderMapper.selectById(id) == null) {
            throw new BusinessException(404, "工单不存在，id = " + id);
        }
        order.setId(id);
        workOrderMapper.updateById(order);
    }

    public void deleteWorkOrder(Long id) {
        if (workOrderMapper.deleteById(id) == 0) {
            throw new BusinessException(404, "工单不存在，id = " + id);
        }
    }

    // ===== 工序 =====
    public IPage<WorkOrderProcess> pageProcess(Integer pageNum, Integer pageSize, String workOrderNo) {
        Page<WorkOrderProcess> page = new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : pageSize);
        LambdaQueryWrapper<WorkOrderProcess> qw = new LambdaQueryWrapper<>();
        qw.eq(workOrderNo != null && !workOrderNo.isBlank(), WorkOrderProcess::getWorkOrderNo, workOrderNo)
          .orderByAsc(WorkOrderProcess::getWorkOrderNo)
          .orderByAsc(WorkOrderProcess::getProcessSeq);
        return processMapper.selectPage(page, qw);
    }

    public void createProcess(WorkOrderProcess process) {
        if (process.getStatus() == null || process.getStatus().isBlank()) {
            process.setStatus("待排产");
        }
        processMapper.insert(process);
    }

    public void updateProcess(Long id, WorkOrderProcess process) {
        if (processMapper.selectById(id) == null) {
            throw new BusinessException(404, "工序不存在，id = " + id);
        }
        process.setId(id);
        processMapper.updateById(process);
    }

    public void deleteProcess(Long id) {
        if (processMapper.deleteById(id) == 0) {
            throw new BusinessException(404, "工序不存在，id = " + id);
        }
    }

    // ===== 产线/设备 =====
    public IPage<ProductionResource> pageResource(Integer pageNum, Integer pageSize, String resourceType) {
        Page<ProductionResource> page = new Page<>(pageNum == null ? 1 : pageNum, pageSize == null ? 10 : pageSize);
        LambdaQueryWrapper<ProductionResource> qw = new LambdaQueryWrapper<>();
        qw.eq(resourceType != null && !resourceType.isBlank(), ProductionResource::getResourceType, resourceType)
          .orderByAsc(ProductionResource::getResourceCode);
        return resourceMapper.selectPage(page, qw);
    }

    public void createResource(ProductionResource resource) {
        Long dup = resourceMapper.selectCount(
                new LambdaQueryWrapper<ProductionResource>()
                        .eq(ProductionResource::getResourceCode, resource.getResourceCode()));
        if (dup != null && dup > 0) {
            throw new BusinessException(409, "资源编码已存在：" + resource.getResourceCode());
        }
        if (resource.getResourceStatus() == null || resource.getResourceStatus().isBlank()) {
            resource.setResourceStatus("可用");
        }
        resourceMapper.insert(resource);
    }

    public void updateResource(Long id, ProductionResource resource) {
        if (resourceMapper.selectById(id) == null) {
            throw new BusinessException(404, "资源不存在，id = " + id);
        }
        resource.setId(id);
        resourceMapper.updateById(resource);
    }

    public void deleteResource(Long id) {
        if (resourceMapper.deleteById(id) == 0) {
            throw new BusinessException(404, "资源不存在，id = " + id);
        }
    }

    // ===== 排产任务提交 =====
    @Transactional(rollbackFor = Exception.class)
    public ScheduleTask submitTask(ScheduleSubmitDTO dto) {
        for (String no : dto.getOrderScope().split(",")) {
            String trimmed = no.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            Long exists = workOrderMapper.selectCount(
                    new LambdaQueryWrapper<WorkOrder>().eq(WorkOrder::getWorkOrderNo, trimmed));
            if (exists == null || exists == 0) {
                throw new BusinessException(404, "工单不存在：" + trimmed);
            }
        }

        Long dup = taskMapper.selectCount(new LambdaQueryWrapper<ScheduleTask>()
                .eq(ScheduleTask::getOrderScope, dto.getOrderScope())
                .eq(ScheduleTask::getStrategyType, dto.getStrategyType())
                .in(ScheduleTask::getTaskStatus, "待执行", "执行中"));
        if (dup != null && dup > 0) {
            throw new BusinessException(409, "相同工单范围与策略已存在待执行任务，请勿重复提交");
        }

        ScheduleTask task = new ScheduleTask();
        task.setTaskNo(dto.getTaskNo() != null && !dto.getTaskNo().isBlank()
                ? dto.getTaskNo() : generateTaskNo());
        task.setStrategyType(dto.getStrategyType());
        task.setOrderScope(dto.getOrderScope());
        task.setPriorityWeight(dto.getPriorityWeight());
        task.setDueToleranceHours(dto.getDueToleranceHours());
        task.setChangeoverPenalty(dto.getChangeoverPenalty());
        task.setTaskStatus("待执行");
        task.setSubmitUser(dto.getSubmitUser());
        task.setStrategyParamJson(buildParamJson(dto));
        taskMapper.insert(task);
        return task;
    }

    public ScheduleTask getTaskByNo(String taskNo) {
        ScheduleTask task = taskMapper.selectOne(
                new LambdaQueryWrapper<ScheduleTask>().eq(ScheduleTask::getTaskNo, taskNo));
        if (task == null) {
            throw new BusinessException(404, "排产任务不存在：" + taskNo);
        }
        return task;
    }

    private String generateTaskNo() {
        return "SCH" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now())
                + String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
    }

    private String buildParamJson(ScheduleSubmitDTO dto) {
        return "{"
                + "\"priorityWeight\":" + (dto.getPriorityWeight() == null ? "null" : dto.getPriorityWeight()) + ","
                + "\"dueToleranceHours\":" + (dto.getDueToleranceHours() == null ? "null" : dto.getDueToleranceHours()) + ","
                + "\"changeoverPenalty\":" + (dto.getChangeoverPenalty() == null ? "null" : dto.getChangeoverPenalty())
                + "}";
    }
}
