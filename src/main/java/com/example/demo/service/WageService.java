package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.EmployeeMapper;
import com.example.demo.mapper.WorkOrderProcessMapper;
import com.example.demo.mapper.WorkReportMapper;
import com.example.demo.pojo.*;
import com.example.demo.vo.WageDetailVO;
import com.example.demo.vo.WageResultVO;
import com.example.demo.vo.WageSummaryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WageService {

    @Autowired
    private WorkReportMapper workReportMapper;

    @Autowired
    private WorkOrderProcessMapper processMapper;

    @Autowired
    private ProcessPriceService processPriceService;

    @Autowired
    private EmployeeMapper employeeMapper;

    /** 按员工汇总某月工资，可按部门、班次过滤 */
    public List<WageSummaryVO> summary(String month, String deptName, String shiftCode) {
        YearMonth ym = resolveMonth(month);
        String dept = (deptName == null || deptName.isBlank()) ? null : deptName.trim();
        List<WorkReport> reports = loadReports(ym, shiftCode);

        Map<String, List<WorkReport>> grouped = reports.stream()
                .collect(Collectors.groupingBy(WorkReport::getEmployeeNo, LinkedHashMap::new, Collectors.toList()));

        List<WageSummaryVO> result = new ArrayList<>();
        for (Map.Entry<String, List<WorkReport>> entry : grouped.entrySet()) {
            Employee employee = employeeMapper.selectOne(new LambdaQueryWrapper<Employee>()
                    .eq(Employee::getEmployeeNo, entry.getKey()));
            if (dept != null && (employee == null || !dept.equals(employee.getDeptName()))) {
                continue;
            }
            List<WageDetailVO> details = entry.getValue().stream()
                    .map(this::toDetail).collect(Collectors.toList());

            WageSummaryVO summary = new WageSummaryVO();
            summary.setEmployeeNo(entry.getKey());
            summary.setEmployeeName(employee == null ? entry.getValue().get(0).getEmployeeName()
                    : employee.getEmployeeName());
            summary.setDeptName(employee == null ? "未知" : employee.getDeptName());
            summary.setReportCount(details.size());
            summary.setTotalQty(entry.getValue().stream()
                    .mapToInt(WorkReport::getQualifiedQty).sum());
            summary.setTotalWage(details.stream()
                    .map(WageDetailVO::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
            result.add(summary);
        }
        return result;
    }

    /** 查询某员工某月工资明细与合计，可按班次过滤 */
    public WageResultVO detail(String employeeNo, String month, String shiftCode) {
        Employee employee = employeeMapper.selectOne(new LambdaQueryWrapper<Employee>()
                .eq(Employee::getEmployeeNo, employeeNo));
        if (employee == null) {
            throw new BusinessException(404, "员工不存在：" + employeeNo);
        }
        YearMonth ym = resolveMonth(month);
        List<WorkReport> reports = loadReports(ym, shiftCode).stream()
                .filter(r -> employeeNo.equals(r.getEmployeeNo()))
                .collect(Collectors.toList());
        List<WageDetailVO> details = reports.stream()
                .map(this::toDetail).collect(Collectors.toList());

        WageResultVO result = new WageResultVO();
        result.setEmployeeNo(employee.getEmployeeNo());
        result.setEmployeeName(employee.getEmployeeName());
        result.setDeptName(employee.getDeptName());
        result.setMonth(ym.toString());
        result.setReportCount(details.size());
        result.setTotalQty(reports.stream().mapToInt(WorkReport::getQualifiedQty).sum());
        result.setTotalWage(details.stream().map(WageDetailVO::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        result.setDetails(details);
        return result;
    }

    /** 加载某月已审核报工，可按班次过滤，按工单/工序排序 */
    private List<WorkReport> loadReports(YearMonth ym, String shiftCode) {
        LambdaQueryWrapper<WorkReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(WorkReport::getReportDate, ym.atDay(1), ym.atEndOfMonth());
        wrapper.eq(WorkReport::getStatus, "已审核");
        if (shiftCode != null && !shiftCode.isBlank()) {
            wrapper.eq(WorkReport::getShiftCode, shiftCode.trim().toUpperCase());
        }
        wrapper.orderByAsc(WorkReport::getWorkOrderNo)
               .orderByAsc(WorkReport::getProcessSeq);
        return workReportMapper.selectList(wrapper);
    }

    /** 单条报工算工资：按工序单价表的规则，计件走单价，计时走时薪 */
    private WageDetailVO toDetail(WorkReport report) {
        List<WorkOrderProcess> procList = processMapper.selectList(new LambdaQueryWrapper<WorkOrderProcess>()
                .eq(WorkOrderProcess::getWorkOrderNo, report.getWorkOrderNo())
                .eq(WorkOrderProcess::getProcessSeq, report.getProcessSeq())
                .last("LIMIT 1"));
        if (procList.isEmpty()) {
            throw new BusinessException(404, "工序定义不存在：" + report.getWorkOrderNo()
                    + " seq" + report.getProcessSeq());
        }
        ProcessPrice price = processPriceService.getByProcessCode(procList.get(0).getProcessCode());
        if (price == null) {
            throw new BusinessException(400, "工序未配置生效单价：" + procList.get(0).getProcessCode());
        }

        BigDecimal amount;
        BigDecimal rate;
        if ("TIME".equals(price.getPriceType())) {
            BigDecimal hours = report.getWorkHours() == null ? BigDecimal.ZERO : report.getWorkHours();
            amount = hours.multiply(price.getHourlyPrice()).setScale(2, RoundingMode.HALF_UP);
            rate = price.getHourlyPrice();
        } else {
            amount = BigDecimal.valueOf(report.getQualifiedQty())
                    .multiply(price.getUnitPrice()).setScale(2, RoundingMode.HALF_UP);
            rate = price.getUnitPrice();
        }

        WageDetailVO detail = new WageDetailVO();
        detail.setReportNo(report.getReportNo());
        detail.setWorkOrderNo(report.getWorkOrderNo());
        detail.setProcessSeq(report.getProcessSeq());
        detail.setProcessName(report.getProcessName());
        detail.setPriceType(price.getPriceType());
        detail.setQualifiedQty(report.getQualifiedQty());
        detail.setDefectQty(report.getDefectQty());
        detail.setUnitPrice(rate);
        detail.setAmount(amount);
        detail.setShiftCode(report.getShiftCode());
        detail.setReportDate(report.getReportDate());
        return detail;
    }

    /** 月份处理，格式 yyyy-MM */
    private YearMonth resolveMonth(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(month.trim());
        } catch (DateTimeParseException e) {
            throw new BusinessException(400, "月份格式应为 yyyy-MM，例如 2026-11");
        }
    }
}
