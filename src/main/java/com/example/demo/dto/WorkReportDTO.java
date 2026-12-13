package com.example.demo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class WorkReportDTO {

    @NotBlank(message = "报工单号不能为空")
    private String reportNo;

    @NotBlank(message = "工单号不能为空")
    private String workOrderNo;

    @NotNull(message = "工序顺序号不能为空")
    private Integer processSeq;

    @NotBlank(message = "工序名称不能为空")
    private String processName;

    @NotBlank(message = "员工工号不能为空")
    private String employeeNo;

    @NotNull(message = "合格数量不能为空")
    @Min(value = 0, message = "合格数量不能为负数")
    private Integer qualifiedQty;

    @Min(value = 0, message = "不合格数量不能为负数")
    private Integer defectQty;

    @NotNull(message = "计件单价不能为空")
    @DecimalMin(value = "0.01", message = "计件单价必须大于0")
    private BigDecimal unitPrice;

    @NotNull(message = "报工日期不能为空")
    private LocalDate reportDate;

    public String getReportNo() { return reportNo; }
    public void setReportNo(String reportNo) { this.reportNo = reportNo; }
    public String getWorkOrderNo() { return workOrderNo; }
    public void setWorkOrderNo(String workOrderNo) { this.workOrderNo = workOrderNo; }
    public Integer getProcessSeq() { return processSeq; }
    public void setProcessSeq(Integer processSeq) { this.processSeq = processSeq; }
    public String getProcessName() { return processName; }
    public void setProcessName(String processName) { this.processName = processName; }
    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public Integer getQualifiedQty() { return qualifiedQty; }
    public void setQualifiedQty(Integer qualifiedQty) { this.qualifiedQty = qualifiedQty; }
    public Integer getDefectQty() { return defectQty; }
    public void setDefectQty(Integer defectQty) { this.defectQty = defectQty; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }
}
