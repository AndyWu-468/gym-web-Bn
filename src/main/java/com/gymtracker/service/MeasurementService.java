package com.gymtracker.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gymtracker.model.entity.BodyMeasurement;

import java.time.LocalDate;

public interface MeasurementService {

    Page<BodyMeasurement> getMeasurements(Long userId, Integer page, Integer size, LocalDate startDate, LocalDate endDate);

    BodyMeasurement getLatest(Long userId);

    BodyMeasurement createMeasurement(Long userId, BodyMeasurement measurement);

    BodyMeasurement updateMeasurement(Long userId, Long id, BodyMeasurement measurement);

    void deleteMeasurement(Long userId, Long id);
}
