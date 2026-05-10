package com.gymtracker.model.dto.response;

import java.math.BigDecimal;

public class VolumeStatsResponse {

    private String period;
    private String date;
    private BigDecimal volume;

    public VolumeStatsResponse(String period, String date, BigDecimal volume) {
        this.period = period;
        this.date = date;
        this.volume = volume;
    }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public BigDecimal getVolume() { return volume; }
    public void setVolume(BigDecimal volume) { this.volume = volume; }
}
