package com.example.demo.vo;

import java.math.BigDecimal;
import java.util.List;

public class WageResultVO {

    private String employeeNo;
    private String employeeName;
    private String deptName;
    private String month;
    private Integer reportCount;
    private Integer totalQty;
    private BigDecimal totalWage;
    private List<WageDetailVO> details;

    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
    public Integer getReportCount() { return reportCount; }
    public void setReportCount(Integer reportCount) { this.reportCount = reportCount; }
    public Integer getTotalQty() { return totalQty; }
    public void setTotalQty(Integer totalQty) { this.totalQty = totalQty; }
    public BigDecimal getTotalWage() { return totalWage; }
    public void setTotalWage(BigDecimal totalWage) { this.totalWage = totalWage; }
    public List<WageDetailVO> getDetails() { return details; }
    public void setDetails(List<WageDetailVO> details) { this.details = details; }
}
