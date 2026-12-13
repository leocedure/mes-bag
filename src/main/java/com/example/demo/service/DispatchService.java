package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.dto.DispatchDTO;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.DispatchTaskMapper;
import com.example.demo.mapper.ScheduleResultDetailMapper;
import com.example.demo.pojo.DispatchTask;
import com.example.demo.pojo.Employee;
import com.example.demo.pojo.ScheduleResultDetail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DispatchService {

    @Autowired
    private DispatchTaskMapper dispatchMapper;

    @Autowired
    private ScheduleResultDetailMapper detailMapper;

    @Autowired
    private EmployeeService employeeService;

    /** 待派工明细：还没有生成派工单的排产明细 */
    public List<ScheduleResultDetail> listPending() {
        List<DispatchTask> dispatched = dispatchMapper.selectList(null);
        List<Long> dispatchedDetailIds = dispatched.stream()
                .map(DispatchTask::getDetailId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<ScheduleResultDetail> wrapper = new LambdaQueryWrapper<>();
        if (!dispatchedDetailIds.isEmpty()) {
            wrapper.notIn(ScheduleResultDetail::getId, dispatchedDetailIds);
        }
        wrapper.orderByAsc(ScheduleResultDetail::getWorkOrderNo)
               .orderByAsc(ScheduleResultDetail::getProcessSeq);
        return detailMapper.selectList(wrapper);
    }

    /** 已派工列表，可按工单、员工过滤 */
    public List<DispatchTask> listDispatched(String workOrderNo, String employeeNo) {
        LambdaQueryWrapper<DispatchTask> wrapper = new LambdaQueryWrapper<>();
        if (workOrderNo != null && !workOrderNo.isBlank()) {
            wrapper.eq(DispatchTask::getWorkOrderNo, workOrderNo);
        }
        if (employeeNo != null && !employeeNo.isBlank()) {
            wrapper.eq(DispatchTask::getEmployeeNo, employeeNo);
        }
        wrapper.orderByAsc(DispatchTask::getWorkOrderNo)
               .orderByAsc(DispatchTask::getProcessSeq);
        return dispatchMapper.selectList(wrapper);
    }

    public DispatchTask getById(Long id) {
        DispatchTask task = dispatchMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(404, "派工单不存在，id = " + id);
        }
        return task;
    }

    /** 派工：把一条排产明细指派给具体工人和班次 */
    @Transactional(rollbackFor = Exception.class)
    public DispatchTask dispatch(DispatchDTO dto) {
        ScheduleResultDetail detail = detailMapper.selectById(dto.getDetailId());
        if (detail == null) {
            throw new BusinessException(404, "排产明细不存在，id = " + dto.getDetailId());
        }

        Long dup = dispatchMapper.selectCount(new LambdaQueryWrapper<DispatchTask>()
                .eq(DispatchTask::getDetailId, dto.getDetailId()));
        if (dup != null && dup > 0) {
            throw new BusinessException(409, "该明细已派工，不能重复派工，detailId = " + dto.getDetailId());
        }

        Employee employee = employeeService.getByEmployeeNo(dto.getEmployeeNo());

        String shift = (dto.getShiftCode() == null || dto.getShiftCode().isBlank())
                ? "DAY" : dto.getShiftCode().trim().toUpperCase();
        if (!"DAY".equals(shift) && !"NIGHT".equals(shift)) {
            throw new BusinessException(400, "班次只能是 DAY（白班）或 NIGHT（夜班）");
        }

        DispatchTask task = new DispatchTask();
        task.setDispatchNo(generateDispatchNo(dto.getDetailId()));
        task.setDetailId(detail.getId());
        task.setWorkOrderNo(detail.getWorkOrderNo());
        task.setProcessSeq(detail.getProcessSeq());
        task.setProcessName(detail.getProcessName());
        task.setResourceCode(detail.getResourceCode());
        task.setPlanStart(detail.getPlanStart());
        task.setPlanEnd(detail.getPlanEnd());
        task.setEmployeeNo(employee.getEmployeeNo());
        task.setEmployeeName(employee.getEmployeeName());
        task.setShiftCode(shift);
        task.setDispatchStatus("已派工");
        dispatchMapper.insert(task);
        return task;
    }

    /** 生成派工单号：DSP + 时间戳 + 明细ID，保证唯一 */
    private String generateDispatchNo(Long detailId) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "DSP" + time + String.format("%03d", detailId % 1000);
    }
}
