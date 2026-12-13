package com.example.demo.vo;

import java.math.BigDecimal;

public class WageSummaryVO {

    private String employeeNo;
    private String employeeName;
    private String deptName;
    private Integer reportCount;
    private Integer totalQty;
    private BigDecimal totalWage;

    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public Integer getReportCount() { return reportCount; }
    public void setReportCount(Integer reportCount) { this.reportCount = reportCount; }
    public Integer getTotalQty() { return totalQty; }
    public void setTotalQty(Integer totalQty) { this.totalQty = totalQty; }
    public BigDecimal getTotalWage() { return totalWage; }
    public void setTotalWage(BigDecimal totalWage) { this.totalWage = totalWage; }
}
