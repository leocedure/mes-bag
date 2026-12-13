package com.example.demo.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("production_resource")
public class ProductionResource {

    @TableId(type = IdType.AUTO)
    private Long id;

    @NotBlank(message = "资源编码不能为空")
    private String resourceCode;

    @NotBlank(message = "资源名称不能为空")
    private String resourceName;

    @NotBlank(message = "资源类型不能为空")
    private String resourceType;

    private BigDecimal capacityPerHour;
    private Integer dailyCapacityMinutes;
    private String resourceStatus;
    private Long lineId;
    private LocalDateTime createTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getResourceCode() { return resourceCode; }
    public void setResourceCode(String resourceCode) { this.resourceCode = resourceCode; }
    public String getResourceName() { return resourceName; }
    public void setResourceName(String resourceName) { this.resourceName = resourceName; }
    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }
    public BigDecimal getCapacityPerHour() { return capacityPerHour; }
    public void setCapacityPerHour(BigDecimal capacityPerHour) { this.capacityPerHour = capacityPerHour; }
    public Integer getDailyCapacityMinutes() { return dailyCapacityMinutes; }
    public void setDailyCapacityMinutes(Integer dailyCapacityMinutes) { this.dailyCapacityMinutes = dailyCapacityMinutes; }
    public String getResourceStatus() { return resourceStatus; }
    public void setResourceStatus(String resourceStatus) { this.resourceStatus = resourceStatus; }
    public Long getLineId() { return lineId; }
    public void setLineId(Long lineId) { this.lineId = lineId; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
