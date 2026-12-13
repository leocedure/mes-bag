package com.example.demo.vo;

import java.math.BigDecimal;
import java.util.List;

public class DashboardVO {

    // ===== 工单 =====
    private Integer totalOrders;
    private List<NameValueVO> orderStatusDist;

    // ===== 派工 =====
    private Long totalDispatch;
    private Long reportedDispatch;

    // ===== 质检 =====
    private Integer inspectionCount;
    private Integer inspectQty;
    private Integer qualifiedQty;
    private Integer defectQty;
    private Integer reworkQty;
    private BigDecimal qualifiedRate;
    private BigDecimal defectRate;
    private BigDecimal reworkRate;
    private List<NameValueVO> resultDist;

    // ===== 薪资 =====
    private Integer wageEmployeeCount;
    private BigDecimal totalWage;

    public Integer getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(Integer totalOrders) {
        this.totalOrders = totalOrders;
    }

    public List<NameValueVO> getOrderStatusDist() {
        return orderStatusDist;
    }

    public void setOrderStatusDist(List<NameValueVO> orderStatusDist) {
        this.orderStatusDist = orderStatusDist;
    }

    public Long getTotalDispatch() {
        return totalDispatch;
    }

    public void setTotalDispatch(Long totalDispatch) {
        this.totalDispatch = totalDispatch;
    }

    public Long getReportedDispatch() {
        return reportedDispatch;
    }

    public void setReportedDispatch(Long reportedDispatch) {
        this.reportedDispatch = reportedDispatch;
    }

    public Integer getInspectionCount() {
        return inspectionCount;
    }

    public void setInspectionCount(Integer inspectionCount) {
        this.inspectionCount = inspectionCount;
    }

    public Integer getInspectQty() {
        return inspectQty;
    }

    public void setInspectQty(Integer inspectQty) {
        this.inspectQty = inspectQty;
    }

    public Integer getQualifiedQty() {
        return qualifiedQty;
    }

    public void setQualifiedQty(Integer qualifiedQty) {
        this.qualifiedQty = qualifiedQty;
    }

    public Integer getDefectQty() {
        return defectQty;
    }

    public void setDefectQty(Integer defectQty) {
        this.defectQty = defectQty;
    }

    public Integer getReworkQty() {
        return reworkQty;
    }

    public void setReworkQty(Integer reworkQty) {
        this.reworkQty = reworkQty;
    }

    public BigDecimal getQualifiedRate() {
        return qualifiedRate;
    }

    public void setQualifiedRate(BigDecimal qualifiedRate) {
        this.qualifiedRate = qualifiedRate;
    }

    public BigDecimal getDefectRate() {
        return defectRate;
    }

    public void setDefectRate(BigDecimal defectRate) {
        this.defectRate = defectRate;
    }

    public BigDecimal getReworkRate() {
        return reworkRate;
    }

    public void setReworkRate(BigDecimal reworkRate) {
        this.reworkRate = reworkRate;
    }

    public List<NameValueVO> getResultDist() {
        return resultDist;
    }

    public void setResultDist(List<NameValueVO> resultDist) {
        this.resultDist = resultDist;
    }

    public Integer getWageEmployeeCount() {
        return wageEmployeeCount;
    }

    public void setWageEmployeeCount(Integer wageEmployeeCount) {
        this.wageEmployeeCount = wageEmployeeCount;
    }

    public BigDecimal getTotalWage() {
        return totalWage;
    }

    public void setTotalWage(BigDecimal totalWage) {
        this.totalWage = totalWage;
    }
}
