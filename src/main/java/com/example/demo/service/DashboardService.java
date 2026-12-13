package com.example.demo.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.mapper.DispatchTaskMapper;
import com.example.demo.mapper.QualityInspectionMapper;
import com.example.demo.mapper.WorkOrderMapper;
import com.example.demo.pojo.DispatchTask;
import com.example.demo.pojo.QualityInspection;
import com.example.demo.pojo.WorkOrder;
import com.example.demo.vo.DashboardVO;
import com.example.demo.vo.NameValueVO;
import com.example.demo.vo.WageSummaryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private WorkOrderMapper workOrderMapper;

    @Autowired
    private DispatchTaskMapper dispatchTaskMapper;

    @Autowired
    private QualityInspectionMapper qualityInspectionMapper;

    @Autowired
    private WageService wageService;

    /** 看板总览：工单计数、质量三率、薪资统计一次返回 */
    public DashboardVO overview(String month) {
        DashboardVO vo = new DashboardVO();

        // ===== 工单：总数 + 按状态分布 =====
        List<WorkOrder> orders = workOrderMapper.selectList(null);
        vo.setTotalOrders(orders.size());
        Map<String, Long> orderStatus = new LinkedHashMap<>();
        for (WorkOrder order : orders) {
            orderStatus.merge(order.getStatus(), 1L, Long::sum);
        }
        List<NameValueVO> orderDist = new ArrayList<>();
        orderStatus.forEach((name, value) -> orderDist.add(new NameValueVO(name, value)));
        vo.setOrderStatusDist(orderDist);

        // ===== 派工：总数 + 已报工数 =====
        vo.setTotalDispatch(dispatchTaskMapper.selectCount(null));
        vo.setReportedDispatch(dispatchTaskMapper.selectCount(new LambdaQueryWrapper<DispatchTask>()
                .eq(DispatchTask::getDispatchStatus, "已报工")));

        // ===== 质检：数量汇总 + 三率 + 结论分布 =====
        List<QualityInspection> inspections = qualityInspectionMapper.selectList(null);
        int inspectQty = 0;
        int qualifiedQty = 0;
        int defectQty = 0;
        int reworkQty = 0;
        Map<String, Long> resultMap = new LinkedHashMap<>();
        for (QualityInspection inspection : inspections) {
            inspectQty += nz(inspection.getInspectQty());
            qualifiedQty += nz(inspection.getQualifiedQty());
            defectQty += nz(inspection.getDefectQty());
            reworkQty += nz(inspection.getReworkQty());
            resultMap.merge(inspection.getInspectResult(), 1L, Long::sum);
        }
        vo.setInspectionCount(inspections.size());
        vo.setInspectQty(inspectQty);
        vo.setQualifiedQty(qualifiedQty);
        vo.setDefectQty(defectQty);
        vo.setReworkQty(reworkQty);

        BigDecimal base = BigDecimal.valueOf(inspectQty);
        if (inspectQty > 0) {
            vo.setQualifiedRate(percent(qualifiedQty, base));
            vo.setDefectRate(percent(defectQty, base));
            vo.setReworkRate(percent(reworkQty, base));
        } else {
            vo.setQualifiedRate(BigDecimal.ZERO);
            vo.setDefectRate(BigDecimal.ZERO);
            vo.setReworkRate(BigDecimal.ZERO);
        }

        List<NameValueVO> resultDist = new ArrayList<>();
        resultMap.forEach((name, value) -> resultDist.add(new NameValueVO(name, value)));
        vo.setResultDist(resultDist);

        // ===== 薪资：复用已验证的工资汇总，保证口径一致 =====
        List<WageSummaryVO> wageList = wageService.summary(month, null, null);
        vo.setWageEmployeeCount(wageList.size());
        vo.setTotalWage(wageList.stream()
                .map(WageSummaryVO::getTotalWage)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        return vo;
    }

    /** 数量转百分比，保留两位小数 */
    private BigDecimal percent(int part, BigDecimal base) {
        return BigDecimal.valueOf(part)
                .multiply(BigDecimal.valueOf(100))
                .divide(base, 2, RoundingMode.HALF_UP);
    }

    private int nz(Integer value) {
        return value == null ? 0 : value;
    }
}
