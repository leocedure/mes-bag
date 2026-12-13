package com.example.demo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReportCreateDTO {

    @NotNull(message = "派工单ID不能为空")
    private Long dispatchId;

    @NotNull(message = "合格数量不能为空")
    @Min(value = 0, message = "合格数量不能为负数")
    private Integer qualifiedQty;

    @Min(value = 0, message = "不合格数量不能为负数")
    private Integer defectQty;

    @DecimalMin(value = "0.00", message = "工时不能为负数")
    private BigDecimal workHours;

    private LocalDate reportDate;

    public Long getDispatchId() { return dispatchId; }
    public void setDispatchId(Long dispatchId) { this.dispatchId = dispatchId; }
    public Integer getQualifiedQty() { return qualifiedQty; }
    public void setQualifiedQty(Integer qualifiedQty) { this.qualifiedQty = qualifiedQty; }
    public Integer getDefectQty() { return defectQty; }
    public void setDefectQty(Integer defectQty) { this.defectQty = defectQty; }
    public BigDecimal getWorkHours() { return workHours; }
    public void setWorkHours(BigDecimal workHours) { this.workHours = workHours; }
    public LocalDate getReportDate() { return reportDate; }
    public void setReportDate(LocalDate reportDate) { this.reportDate = reportDate; }
}
