package com.example.demo.vo;

import com.example.demo.pojo.ScheduleResultDetail;

import java.time.LocalDateTime;
import java.util.List;

public class ScheduleResultVO {

    private String taskNo;
    private String workOrderNo;
    private String strategyType;
    private LocalDateTime planStart;
    private LocalDateTime planEnd;
    private Integer makespanMinutes;
    private String dueRisk;
    private String conflictDesc;
    private List<ScheduleResultDetail> details;

    public String getTaskNo() { return taskNo; }
    public void setTaskNo(String taskNo) { this.taskNo = taskNo; }
    public String getWorkOrderNo() { return workOrderNo; }
    public void setWorkOrderNo(String workOrderNo) { this.workOrderNo = workOrderNo; }
    public String getStrategyType() { return strategyType; }
    public void setStrategyType(String strategyType) { this.strategyType = strategyType; }
    public LocalDateTime getPlanStart() { return planStart; }
    public void setPlanStart(LocalDateTime planStart) { this.planStart = planStart; }
    public LocalDateTime getPlanEnd() { return planEnd; }
    public void setPlanEnd(LocalDateTime planEnd) { this.planEnd = planEnd; }
    public Integer getMakespanMinutes() { return makespanMinutes; }
    public void setMakespanMinutes(Integer makespanMinutes) { this.makespanMinutes = makespanMinutes; }
    public String getDueRisk() { return dueRisk; }
    public void setDueRisk(String dueRisk) { this.dueRisk = dueRisk; }
    public String getConflictDesc() { return conflictDesc; }
    public void setConflictDesc(String conflictDesc) { this.conflictDesc = conflictDesc; }
    public List<ScheduleResultDetail> getDetails() { return details; }
    public void setDetails(List<ScheduleResultDetail> details) { this.details = details; }
}
