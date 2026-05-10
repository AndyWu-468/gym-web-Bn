package com.gymtracker.model.dto.request;

import java.math.BigDecimal;

public class UpdateSetRequest {

    private BigDecimal weightKg;
    private Integer reps;
    private BigDecimal rpe;
    private Boolean isWarmup;
    private Integer setNumber;

    public BigDecimal getWeightKg() { return weightKg; }
    public void setWeightKg(BigDecimal weightKg) { this.weightKg = weightKg; }
    public Integer getReps() { return reps; }
    public void setReps(Integer reps) { this.reps = reps; }
    public BigDecimal getRpe() { return rpe; }
    public void setRpe(BigDecimal rpe) { this.rpe = rpe; }
    public Boolean getIsWarmup() { return isWarmup; }
    public void setIsWarmup(Boolean isWarmup) { this.isWarmup = isWarmup; }
    public Integer getSetNumber() { return setNumber; }
    public void setSetNumber(Integer setNumber) { this.setNumber = setNumber; }
}
