package com.example.demo.pojo;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("schedule_result")
public class ScheduleResult {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String taskNo;
    private String workOrderNo;
    private String strategyType;
    private LocalDateTime planStart;
    private LocalDateTime planEnd;
    private Integer makespanMinutes;
    private String dueRisk;
    private String conflictDesc;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
