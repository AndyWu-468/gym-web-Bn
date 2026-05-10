package com.gymtracker.model.dto.response;

import java.math.BigDecimal;

public class StrengthStatsResponse {

    private String date;
    private BigDecimal estimatedOneRM;
    private BigDecimal weight;
    private Integer reps;

    public StrengthStatsResponse(String date, BigDecimal estimatedOneRM, BigDecimal weight, Integer reps) {
        this.date = date;
        this.estimatedOneRM = estimatedOneRM;
        this.weight = weight;
        this.reps = reps;
    }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public BigDecimal getEstimatedOneRM() { return estimatedOneRM; }
    public void setEstimatedOneRM(BigDecimal estimatedOneRM) { this.estimatedOneRM = estimatedOneRM; }
    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }
    public Integer getReps() { return reps; }
    public void setReps(Integer reps) { this.reps = reps; }
}
