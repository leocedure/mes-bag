package com.example.demo.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public class ScheduleSubmitDTO {

    private String taskNo;

    @NotBlank(message = "策略类型不能为空")
    private String strategyType;

    @NotBlank(message = "工单范围不能为空")
    private String orderScope;

    @DecimalMin(value = "0.0", message = "优先级权重不能为负数")
    private BigDecimal priorityWeight;

    @Min(value = 0, message = "交期容忍度不能为负数")
    private Integer dueToleranceHours;

    @DecimalMin(value = "0.0", message = "换线惩罚不能为负数")
    private BigDecimal changeoverPenalty;

    private String submitUser;

    public String getTaskNo() { return taskNo; }
    public void setTaskNo(String taskNo) { this.taskNo = taskNo; }
    public String getStrategyType() { return strategyType; }
    public void setStrategyType(String strategyType) { this.strategyType = strategyType; }
    public String getOrderScope() { return orderScope; }
    public void setOrderScope(String orderScope) { this.orderScope = orderScope; }
    public BigDecimal getPriorityWeight() { return priorityWeight; }
    public void setPriorityWeight(BigDecimal priorityWeight) { this.priorityWeight = priorityWeight; }
    public Integer getDueToleranceHours() { return dueToleranceHours; }
    public void setDueToleranceHours(Integer dueToleranceHours) { this.dueToleranceHours = dueToleranceHours; }
    public BigDecimal getChangeoverPenalty() { return changeoverPenalty; }
    public void setChangeoverPenalty(BigDecimal changeoverPenalty) { this.changeoverPenalty = changeoverPenalty; }
    public String getSubmitUser() { return submitUser; }
    public void setSubmitUser(String submitUser) { this.submitUser = submitUser; }
}
