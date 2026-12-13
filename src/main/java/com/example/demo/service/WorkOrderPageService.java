package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.mapper.WorkOrderMapper;
import com.example.demo.pojo.WorkOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WorkOrderPageService {

    @Autowired
    private WorkOrderMapper workOrderMapper;

    public IPage<WorkOrder> pageQuery(Integer pageNum, Integer pageSize,
                                      String workOrderNo, String status, Integer maxPriority) {

        Page<WorkOrder> page = new Page<>(
                pageNum == null ? 1 : pageNum,
                pageSize == null ? 10 : pageSize);

        LambdaQueryWrapper<WorkOrder> qw = new LambdaQueryWrapper<>();
        qw.like(workOrderNo != null && !workOrderNo.isBlank(), WorkOrder::getWorkOrderNo, workOrderNo)
          .eq(status != null && !status.isBlank(), WorkOrder::getStatus, status)
          .le(maxPriority != null, WorkOrder::getPriority, maxPriority)
          .orderByAsc(WorkOrder::getId);

        return workOrderMapper.selectPage(page, qw);
    }

    public WorkOrder getById(Long id) {
        return workOrderMapper.selectById(id);
    }
}
