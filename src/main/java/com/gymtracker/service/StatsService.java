package com.gymtracker.service;

import com.gymtracker.model.dto.response.DashboardSummaryResponse;
import com.gymtracker.model.dto.response.StrengthStatsResponse;
import com.gymtracker.model.dto.response.VolumeStatsResponse;

import java.time.LocalDate;
import java.util.List;

public interface StatsService {

    DashboardSummaryResponse getSummary(Long userId);

    List<VolumeStatsResponse> getVolume(Long userId, Long exerciseId, LocalDate startDate, LocalDate endDate, String period);

    List<StrengthStatsResponse> getStrength(Long userId, Long exerciseId, LocalDate startDate, LocalDate endDate);

    List<?> getMeasurements(Long userId, LocalDate startDate, LocalDate endDate);
}
