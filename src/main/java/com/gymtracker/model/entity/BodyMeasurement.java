package com.gymtracker.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("body_measurements")
public class BodyMeasurement {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private LocalDate measuredAt;
    private BigDecimal weightKg;
    private BigDecimal bodyFatPercentage;
    private BigDecimal chestCm;
    private BigDecimal waistCm;
    private BigDecimal hipCm;
    private BigDecimal leftArmCm;
    private BigDecimal rightArmCm;
    private BigDecimal leftThighCm;
    private BigDecimal rightThighCm;
    private BigDecimal leftCalfCm;
    private BigDecimal rightCalfCm;
    private String notes;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public LocalDate getMeasuredAt() { return measuredAt; }
    public void setMeasuredAt(LocalDate measuredAt) { this.measuredAt = measuredAt; }
    public BigDecimal getWeightKg() { return weightKg; }
    public void setWeightKg(BigDecimal weightKg) { this.weightKg = weightKg; }
    public BigDecimal getBodyFatPercentage() { return bodyFatPercentage; }
    public void setBodyFatPercentage(BigDecimal bodyFatPercentage) { this.bodyFatPercentage = bodyFatPercentage; }
    public BigDecimal getChestCm() { return chestCm; }
    public void setChestCm(BigDecimal chestCm) { this.chestCm = chestCm; }
    public BigDecimal getWaistCm() { return waistCm; }
    public void setWaistCm(BigDecimal waistCm) { this.waistCm = waistCm; }
    public BigDecimal getHipCm() { return hipCm; }
    public void setHipCm(BigDecimal hipCm) { this.hipCm = hipCm; }
    public BigDecimal getLeftArmCm() { return leftArmCm; }
    public void setLeftArmCm(BigDecimal leftArmCm) { this.leftArmCm = leftArmCm; }
    public BigDecimal getRightArmCm() { return rightArmCm; }
    public void setRightArmCm(BigDecimal rightArmCm) { this.rightArmCm = rightArmCm; }
    public BigDecimal getLeftThighCm() { return leftThighCm; }
    public void setLeftThighCm(BigDecimal leftThighCm) { this.leftThighCm = leftThighCm; }
    public BigDecimal getRightThighCm() { return rightThighCm; }
    public void setRightThighCm(BigDecimal rightThighCm) { this.rightThighCm = rightThighCm; }
    public BigDecimal getLeftCalfCm() { return leftCalfCm; }
    public void setLeftCalfCm(BigDecimal leftCalfCm) { this.leftCalfCm = leftCalfCm; }
    public BigDecimal getRightCalfCm() { return rightCalfCm; }
    public void setRightCalfCm(BigDecimal rightCalfCm) { this.rightCalfCm = rightCalfCm; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
