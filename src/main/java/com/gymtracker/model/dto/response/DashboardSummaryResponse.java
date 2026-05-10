package com.gymtracker.model.dto.response;

import com.gymtracker.model.entity.WorkoutSession;

import java.math.BigDecimal;

public class DashboardSummaryResponse {

    private long sessionsThisMonth;
    private BigDecimal volumeThisWeek;
    private int currentStreak;
    private int totalPRs;
    private SessionDetailResponse lastSession;

    public long getSessionsThisMonth() { return sessionsThisMonth; }
    public void setSessionsThisMonth(long sessionsThisMonth) { this.sessionsThisMonth = sessionsThisMonth; }
    public BigDecimal getVolumeThisWeek() { return volumeThisWeek; }
    public void setVolumeThisWeek(BigDecimal volumeThisWeek) { this.volumeThisWeek = volumeThisWeek; }
    public int getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(int currentStreak) { this.currentStreak = currentStreak; }
    public int getTotalPRs() { return totalPRs; }
    public void setTotalPRs(int totalPRs) { this.totalPRs = totalPRs; }
    public SessionDetailResponse getLastSession() { return lastSession; }
    public void setLastSession(SessionDetailResponse lastSession) { this.lastSession = lastSession; }
}
