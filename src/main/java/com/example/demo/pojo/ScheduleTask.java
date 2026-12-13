package com.example.demo.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("schedule_task")
public class ScheduleTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String taskNo;
    private String strategyType;
    private String strategyParamJson;
    private String orderScope;
    private BigDecimal priorityWeight;
    private Integer dueToleranceHours;
    private BigDecimal changeoverPenalty;
    private String taskStatus;
    private String submitUser;
    private LocalDateTime submitTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTaskNo() { return taskNo; }
    public void setTaskNo(String taskNo) { this.taskNo = taskNo; }
    public String getStrategyType() { return strategyType; }
    public void setStrategyType(String strategyType) { this.strategyType = strategyType; }
    public String getStrategyParamJson() { return strategyParamJson; }
    public void setStrategyParamJson(String strategyParamJson) { this.strategyParamJson = strategyParamJson; }
    public String getOrderScope() { return orderScope; }
    public void setOrderScope(String orderScope) { this.orderScope = orderScope; }
    public BigDecimal getPriorityWeight() { return priorityWeight; }
    public void setPriorityWeight(BigDecimal priorityWeight) { this.priorityWeight = priorityWeight; }
    public Integer getDueToleranceHours() { return dueToleranceHours; }
    public void setDueToleranceHours(Integer dueToleranceHours) { this.dueToleranceHours = dueToleranceHours; }
    public BigDecimal getChangeoverPenalty() { return changeoverPenalty; }
    public void setChangeoverPenalty(BigDecimal changeoverPenalty) { this.changeoverPenalty = changeoverPenalty; }
    public String getTaskStatus() { return taskStatus; }
    public void setTaskStatus(String taskStatus) { this.taskStatus = taskStatus; }
    public String getSubmitUser() { return submitUser; }
    public void setSubmitUser(String submitUser) { this.submitUser = submitUser; }
    public LocalDateTime getSubmitTime() { return submitTime; }
    public void setSubmitTime(LocalDateTime submitTime) { this.submitTime = submitTime; }
}
