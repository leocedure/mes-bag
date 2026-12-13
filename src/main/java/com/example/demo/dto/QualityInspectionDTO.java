package com.example.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class QualityInspectionDTO {

    @NotNull(message = "报工记录ID不能为空")
    private Long reportId;

    @Min(value = 0, message = "返工数量不能为负数")
    private Integer reworkQty;

    private String inspector;

    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }
    public Integer getReworkQty() { return reworkQty; }
    public void setReworkQty(Integer reworkQty) { this.reworkQty = reworkQty; }
    public String getInspector() { return inspector; }
    public void setInspector(String inspector) { this.inspector = inspector; }
}
