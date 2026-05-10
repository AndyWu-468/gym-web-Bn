package com.gymtracker.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gymtracker.common.PageResult;
import com.gymtracker.common.Result;
import com.gymtracker.model.entity.BodyMeasurement;
import com.gymtracker.service.MeasurementService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/measurements")
public class MeasurementController {

    private final MeasurementService measurementService;

    public MeasurementController(MeasurementService measurementService) {
        this.measurementService = measurementService;
    }

    @GetMapping
    public Result<PageResult<BodyMeasurement>> getMeasurements(
            Authentication authentication,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long userId = Long.valueOf(authentication.getName());
        Page<BodyMeasurement> result = measurementService.getMeasurements(userId, page, size, startDate, endDate);
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    @GetMapping("/latest")
    public Result<BodyMeasurement> getLatest(Authentication authentication) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(measurementService.getLatest(userId));
    }

    @PostMapping
    public Result<BodyMeasurement> createMeasurement(Authentication authentication,
                                                       @RequestBody BodyMeasurement measurement) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(measurementService.createMeasurement(userId, measurement));
    }

    @PutMapping("/{id}")
    public Result<BodyMeasurement> updateMeasurement(Authentication authentication,
                                                       @PathVariable Long id,
                                                       @RequestBody BodyMeasurement measurement) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(measurementService.updateMeasurement(userId, id, measurement));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteMeasurement(Authentication authentication, @PathVariable Long id) {
        Long userId = Long.valueOf(authentication.getName());
        measurementService.deleteMeasurement(userId, id);
        return Result.success();
    }
}
