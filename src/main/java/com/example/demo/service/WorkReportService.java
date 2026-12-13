package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.dto.ReportCreateDTO;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.DispatchTaskMapper;
import com.example.demo.mapper.WorkOrderProcessMapper;
import com.example.demo.mapper.WorkReportMapper;
import com.example.demo.pojo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class WorkReportService {

    @Autowired
    private WorkReportMapper workReportMapper;

    @Autowired
    private DispatchTaskMapper dispatchMapper;

    @Autowired
    private WorkOrderProcessMapper processMapper;

    @Autowired
    private ProcessPriceService processPriceService;

    /** 按派工单报工：信息来自派工单，单价自动取工序单价表 */
    @Transactional(rollbackFor = Exception.class)
    public WorkReport createReport(ReportCreateDTO dto) {
        DispatchTask dispatch = dispatchMapper.selectById(dto.getDispatchId());
        if (dispatch == null) {
            throw new BusinessException(404, "派工单不存在，id = " + dto.getDispatchId());
        }
        if ("已报工".equals(dispatch.getDispatchStatus())) {
            throw new BusinessException(409, "该派工单已报工，不能重复报工，dispatchId = " + dispatch.getId());
        }

        Long exists = workReportMapper.selectCount(new LambdaQueryWrapper<WorkReport>()
                .eq(WorkReport::getDispatchId, dispatch.getId()));
        if (exists != null && exists > 0) {
            throw new BusinessException(409, "该派工单已存在报工记录，dispatchId = " + dispatch.getId());
        }

        // 通过工单+工序号取工序编码，再取已配置的工序单价
        // 同一工序号可能存在重复行（如质检），与排产引擎一致按 process_seq 取第一条
        List<WorkOrderProcess> procList = processMapper.selectList(new LambdaQueryWrapper<WorkOrderProcess>()
                .eq(WorkOrderProcess::getWorkOrderNo, dispatch.getWorkOrderNo())
                .eq(WorkOrderProcess::getProcessSeq, dispatch.getProcessSeq())
                .last("LIMIT 1"));
        if (procList.isEmpty()) {
            throw new BusinessException(404, "工序定义不存在：" + dispatch.getWorkOrderNo()
                    + " seq" + dispatch.getProcessSeq());
        }
        WorkOrderProcess process = procList.get(0);
        ProcessPrice price = processPriceService.getByProcessCode(process.getProcessCode());
        if (price == null) {
            throw new BusinessException(400, "工序未配置生效单价，无法报工：" + process.getProcessCode());
        }

        // 报工日期：默认今天，且不能早于计划日期
        LocalDate reportDate = dto.getReportDate() == null ? LocalDate.now() : dto.getReportDate();
        if (reportDate.isBefore(dispatch.getPlanStart().toLocalDate())) {
            throw new BusinessException(400, "报工日期不能早于计划日期 "
                    + dispatch.getPlanStart().toLocalDate());
        }

        // 工时：默认取计划时长，否则用传入的实际工时
        BigDecimal workHours = dto.getWorkHours();
        if (workHours == null) {
            long minutes = Duration.between(dispatch.getPlanStart(), dispatch.getPlanEnd()).toMinutes();
            workHours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        }

        int defectQty = dto.getDefectQty() == null ? 0 : dto.getDefectQty();
        String qualityStatus = defectQty == 0 ? "合格" : "异常";

        WorkReport report = new WorkReport();
        report.setDispatchId(dispatch.getId());
        report.setReportNo(generateReportNo(dispatch.getId()));
        report.setWorkOrderNo(dispatch.getWorkOrderNo());
        report.setProcessSeq(dispatch.getProcessSeq());
        report.setProcessName(dispatch.getProcessName());
        report.setEmployeeNo(dispatch.getEmployeeNo());
        report.setEmployeeName(dispatch.getEmployeeName());
        report.setQualifiedQty(dto.getQualifiedQty());
        report.setDefectQty(defectQty);
        report.setWorkHours(workHours);
        report.setShiftCode(dispatch.getShiftCode());
        report.setQualityStatus(qualityStatus);
        report.setUnitPrice(price.getUnitPrice());
        report.setReportDate(reportDate);
        report.setStatus("已审核");
        workReportMapper.insert(report);

        // 回写派工单状态
        dispatch.setDispatchStatus("已报工");
        dispatchMapper.updateById(dispatch);
        return report;
    }

    /** 报工列表，可按员工、工单过滤 */
    public List<WorkReport> list(String employeeNo, String workOrderNo) {
        LambdaQueryWrapper<WorkReport> wrapper = new LambdaQueryWrapper<>();
        if (employeeNo != null && !employeeNo.isBlank()) {
            wrapper.eq(WorkReport::getEmployeeNo, employeeNo);
        }
        if (workOrderNo != null && !workOrderNo.isBlank()) {
            wrapper.eq(WorkReport::getWorkOrderNo, workOrderNo);
        }
        wrapper.orderByAsc(WorkReport::getWorkOrderNo)
               .orderByAsc(WorkReport::getProcessSeq);
        return workReportMapper.selectList(wrapper);
    }

    public WorkReport getById(Long id) {
        WorkReport report = workReportMapper.selectById(id);
        if (report == null) {
            throw new BusinessException(404, "报工记录不存在，id = " + id);
        }
        return report;
    }

    /** 报工单号：WR + 时间戳 + 派工单ID，保证唯一 */
    private String generateReportNo(Long dispatchId) {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "WR" + time + String.format("%03d", dispatchId % 1000);
    }
}
