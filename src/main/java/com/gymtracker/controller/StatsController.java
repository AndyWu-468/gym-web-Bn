package com.gymtracker.controller;

import com.gymtracker.common.Result;
import com.gymtracker.model.dto.response.DashboardSummaryResponse;
import com.gymtracker.model.dto.response.StrengthStatsResponse;
import com.gymtracker.model.dto.response.VolumeStatsResponse;
import com.gymtracker.model.entity.BodyMeasurement;
import com.gymtracker.service.StatsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/summary")
    public Result<DashboardSummaryResponse> getSummary(Authentication authentication) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(statsService.getSummary(userId));
    }

    @GetMapping("/volume")
    public Result<List<VolumeStatsResponse>> getVolume(
            Authentication authentication,
            @RequestParam(required = false) Long exerciseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "week") String period) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(statsService.getVolume(userId, exerciseId, startDate, endDate, period));
    }

    @GetMapping("/strength")
    public Result<List<StrengthStatsResponse>> getStrength(
            Authentication authentication,
            @RequestParam Long exerciseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(statsService.getStrength(userId, exerciseId, startDate, endDate));
    }

    @GetMapping("/measurements")
    public Result<List<BodyMeasurement>> getMeasurements(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success((List<BodyMeasurement>) statsService.getMeasurements(userId, startDate, endDate));
    }
}
