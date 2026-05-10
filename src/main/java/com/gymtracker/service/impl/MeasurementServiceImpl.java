package com.gymtracker.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gymtracker.common.BusinessException;
import com.gymtracker.mapper.BodyMeasurementMapper;
import com.gymtracker.model.entity.BodyMeasurement;
import com.gymtracker.service.MeasurementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class MeasurementServiceImpl implements MeasurementService {

    private final BodyMeasurementMapper measurementMapper;

    public MeasurementServiceImpl(BodyMeasurementMapper measurementMapper) {
        this.measurementMapper = measurementMapper;
    }

    @Override
    public Page<BodyMeasurement> getMeasurements(Long userId, Integer page, Integer size,
                                                  LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<BodyMeasurement> wrapper = new LambdaQueryWrapper<BodyMeasurement>()
                .eq(BodyMeasurement::getUserId, userId)
                .orderByDesc(BodyMeasurement::getMeasuredAt);

        if (startDate != null) wrapper.ge(BodyMeasurement::getMeasuredAt, startDate);
        if (endDate != null) wrapper.le(BodyMeasurement::getMeasuredAt, endDate);

        return measurementMapper.selectPage(Page.of(page, size), wrapper);
    }

    @Override
    public BodyMeasurement getLatest(Long userId) {
        BodyMeasurement measurement = measurementMapper.selectOne(
                new LambdaQueryWrapper<BodyMeasurement>()
                        .eq(BodyMeasurement::getUserId, userId)
                        .orderByDesc(BodyMeasurement::getMeasuredAt)
                        .last("LIMIT 1")
        );
        if (measurement == null) {
            throw new BusinessException(404, "还没有身体数据记录");
        }
        return measurement;
    }

    @Override
    @Transactional
    public BodyMeasurement createMeasurement(Long userId, BodyMeasurement measurement) {
        measurement.setUserId(userId);
        if (measurement.getMeasuredAt() == null) {
            measurement.setMeasuredAt(LocalDate.now());
        }
        measurementMapper.insert(measurement);
        return measurement;
    }

    @Override
    @Transactional
    public BodyMeasurement updateMeasurement(Long userId, Long id, BodyMeasurement measurement) {
        BodyMeasurement existing = measurementMapper.selectById(id);
        if (existing == null) throw new BusinessException(404, "记录不存在");
        if (!existing.getUserId().equals(userId)) throw new BusinessException(403, "无权操作");

        measurement.setId(id);
        measurementMapper.updateById(measurement);
        return measurementMapper.selectById(id);
    }

    @Override
    @Transactional
    public void deleteMeasurement(Long userId, Long id) {
        BodyMeasurement existing = measurementMapper.selectById(id);
        if (existing == null) throw new BusinessException(404, "记录不存在");
        if (!existing.getUserId().equals(userId)) throw new BusinessException(403, "无权操作");
        measurementMapper.deleteById(id);
    }
}
