package com.example.demo.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

@TableName("schedule_result_detail")
public class ScheduleResultDetail {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long resultId;
    private String workOrderNo;
    private Integer processSeq;
    private String processName;
    private String resourceCode;
    private LocalDateTime planStart;
    private LocalDateTime planEnd;
    private Integer durationMinutes;
    private String constraintNote;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getResultId() { return resultId; }
    public void setResultId(Long resultId) { this.resultId = resultId; }
    public String getWorkOrderNo() { return workOrderNo; }
    public void setWorkOrderNo(String workOrderNo) { this.workOrderNo = workOrderNo; }
    public Integer getProcessSeq() { return processSeq; }
    public void setProcessSeq(Integer processSeq) { this.processSeq = processSeq; }
    public String getProcessName() { return processName; }
    public void setProcessName(String processName) { this.processName = processName; }
    public String getResourceCode() { return resourceCode; }
    public void setResourceCode(String resourceCode) { this.resourceCode = resourceCode; }
    public LocalDateTime getPlanStart() { return planStart; }
    public void setPlanStart(LocalDateTime planStart) { this.planStart = planStart; }
    public LocalDateTime getPlanEnd() { return planEnd; }
    public void setPlanEnd(LocalDateTime planEnd) { this.planEnd = planEnd; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
    public String getConstraintNote() { return constraintNote; }
    public void setConstraintNote(String constraintNote) { this.constraintNote = constraintNote; }
}
