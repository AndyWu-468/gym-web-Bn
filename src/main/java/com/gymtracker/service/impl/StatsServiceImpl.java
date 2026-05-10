package com.gymtracker.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gymtracker.mapper.*;
import com.gymtracker.model.dto.response.*;
import com.gymtracker.model.entity.*;
import com.gymtracker.service.StatsService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatsServiceImpl implements StatsService {

    private final WorkoutSessionMapper sessionMapper;
    private final WorkoutExerciseMapper workoutExerciseMapper;
    private final WorkoutSetMapper workoutSetMapper;
    private final ExerciseMapper exerciseMapper;
    private final BodyMeasurementMapper measurementMapper;

    public StatsServiceImpl(WorkoutSessionMapper sessionMapper,
                            WorkoutExerciseMapper workoutExerciseMapper,
                            WorkoutSetMapper workoutSetMapper,
                            ExerciseMapper exerciseMapper,
                            BodyMeasurementMapper measurementMapper) {
        this.sessionMapper = sessionMapper;
        this.workoutExerciseMapper = workoutExerciseMapper;
        this.workoutSetMapper = workoutSetMapper;
        this.exerciseMapper = exerciseMapper;
        this.measurementMapper = measurementMapper;
    }

    @Override
    public DashboardSummaryResponse getSummary(Long userId) {
        DashboardSummaryResponse summary = new DashboardSummaryResponse();

        // Sessions this month
        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        long sessionsThisMonth = sessionMapper.selectCount(
                new LambdaQueryWrapper<WorkoutSession>()
                        .eq(WorkoutSession::getUserId, userId)
                        .ge(WorkoutSession::getStartedAt, monthStart.atStartOfDay())
        );
        summary.setSessionsThisMonth(sessionsThisMonth);

        // Volume this week
        LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<WorkoutSession> weekSessions = sessionMapper.selectList(
                new LambdaQueryWrapper<WorkoutSession>()
                        .eq(WorkoutSession::getUserId, userId)
                        .ge(WorkoutSession::getStartedAt, weekStart.atStartOfDay())
        );

        BigDecimal weekVolume = BigDecimal.ZERO;
        for (WorkoutSession session : weekSessions) {
            List<WorkoutExercise> exercises = workoutExerciseMapper.selectList(
                    new LambdaQueryWrapper<WorkoutExercise>()
                            .eq(WorkoutExercise::getWorkoutSessionId, session.getId())
            );
            for (WorkoutExercise we : exercises) {
                List<WorkoutSet> sets = workoutSetMapper.selectList(
                        new LambdaQueryWrapper<WorkoutSet>()
                                .eq(WorkoutSet::getWorkoutExerciseId, we.getId())
                );
                for (WorkoutSet set : sets) {
                    if (!set.getIsWarmup()) {
                        weekVolume = weekVolume.add(
                                set.getWeightKg().multiply(BigDecimal.valueOf(set.getReps()))
                        );
                    }
                }
            }
        }
        summary.setVolumeThisWeek(weekVolume);

        // Current streak
        int streak = 0;
        LocalDate cursor = LocalDate.now();
        while (true) {
            long count = sessionMapper.selectCount(
                    new LambdaQueryWrapper<WorkoutSession>()
                            .eq(WorkoutSession::getUserId, userId)
                            .ge(WorkoutSession::getStartedAt, cursor.atStartOfDay())
                            .lt(WorkoutSession::getStartedAt, cursor.plusDays(1).atStartOfDay())
            );
            if (count > 0) {
                streak++;
                cursor = cursor.minusDays(1);
            } else {
                break;
            }
        }
        summary.setCurrentStreak(streak);

        // Total PRs (unique exercises where user has recorded sets)
        List<WorkoutSession> allSessions = sessionMapper.selectList(
                new LambdaQueryWrapper<WorkoutSession>().eq(WorkoutSession::getUserId, userId)
        );
        Set<Long> exerciseIds = new HashSet<>();
        for (WorkoutSession session : allSessions) {
            List<WorkoutExercise> exercises = workoutExerciseMapper.selectList(
                    new LambdaQueryWrapper<WorkoutExercise>()
                            .eq(WorkoutExercise::getWorkoutSessionId, session.getId())
            );
            exerciseIds.addAll(exercises.stream().map(WorkoutExercise::getExerciseId).collect(Collectors.toSet()));
        }
        summary.setTotalPRs(exerciseIds.size());

        // Last session
        WorkoutSession lastSession = sessionMapper.selectOne(
                new LambdaQueryWrapper<WorkoutSession>()
                        .eq(WorkoutSession::getUserId, userId)
                        .orderByDesc(WorkoutSession::getStartedAt)
                        .last("LIMIT 1")
        );
        if (lastSession != null) {
            List<WorkoutExercise> exercises = workoutExerciseMapper.selectList(
                    new LambdaQueryWrapper<WorkoutExercise>()
                            .eq(WorkoutExercise::getWorkoutSessionId, lastSession.getId())
            );
            List<Long> weIds = exercises.stream().map(WorkoutExercise::getId).toList();
            List<WorkoutSet> allSets = weIds.isEmpty() ? Collections.emptyList() :
                    workoutSetMapper.selectList(
                            new LambdaQueryWrapper<WorkoutSet>().in(WorkoutSet::getWorkoutExerciseId, weIds)
                    );
            List<Long> exIds = exercises.stream().map(WorkoutExercise::getExerciseId).distinct().toList();
            Map<Long, String> names = exIds.isEmpty() ? Collections.emptyMap() :
                    exerciseMapper.selectBatchIds(exIds).stream()
                            .collect(Collectors.toMap(Exercise::getId, Exercise::getName));
            summary.setLastSession(SessionDetailResponse.fromEntity(lastSession, exercises, allSets, names));
        }

        return summary;
    }

    @Override
    public List<VolumeStatsResponse> getVolume(Long userId, Long exerciseId, LocalDate startDate, LocalDate endDate, String period) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(1);
        if (endDate == null) endDate = LocalDate.now();

        List<WorkoutSession> sessions = sessionMapper.selectList(
                new LambdaQueryWrapper<WorkoutSession>()
                        .eq(WorkoutSession::getUserId, userId)
                        .ge(WorkoutSession::getStartedAt, startDate.atStartOfDay())
                        .le(WorkoutSession::getStartedAt, endDate.plusDays(1).atStartOfDay())
                        .orderByAsc(WorkoutSession::getStartedAt)
        );

        Map<String, BigDecimal> volumeByPeriod = new LinkedHashMap<>();
        for (WorkoutSession session : sessions) {
            String key = "week".equals(period)
                    ? session.getStartedAt().toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).toString()
                    : session.getStartedAt().toLocalDate().toString();

            List<WorkoutExercise> exercises = workoutExerciseMapper.selectList(
                    new LambdaQueryWrapper<WorkoutExercise>()
                            .eq(WorkoutExercise::getWorkoutSessionId, session.getId())
            );

            for (WorkoutExercise we : exercises) {
                if (exerciseId != null && !we.getExerciseId().equals(exerciseId)) continue;

                List<WorkoutSet> sets = workoutSetMapper.selectList(
                        new LambdaQueryWrapper<WorkoutSet>()
                                .eq(WorkoutSet::getWorkoutExerciseId, we.getId())
                );

                for (WorkoutSet set : sets) {
                    if (!set.getIsWarmup()) {
                        BigDecimal vol = set.getWeightKg().multiply(BigDecimal.valueOf(set.getReps()));
                        volumeByPeriod.merge(key, vol, BigDecimal::add);
                    }
                }
            }
        }

        return volumeByPeriod.entrySet().stream()
                .map(e -> new VolumeStatsResponse(period, e.getKey(), e.getValue()))
                .toList();
    }

    @Override
    public List<StrengthStatsResponse> getStrength(Long userId, Long exerciseId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(3);
        if (endDate == null) endDate = LocalDate.now();

        List<WorkoutSession> sessions = sessionMapper.selectList(
                new LambdaQueryWrapper<WorkoutSession>()
                        .eq(WorkoutSession::getUserId, userId)
                        .ge(WorkoutSession::getStartedAt, startDate.atStartOfDay())
                        .le(WorkoutSession::getStartedAt, endDate.plusDays(1).atStartOfDay())
                        .orderByAsc(WorkoutSession::getStartedAt)
        );

        List<StrengthStatsResponse> result = new ArrayList<>();
        for (WorkoutSession session : sessions) {
            List<WorkoutExercise> exercises = workoutExerciseMapper.selectList(
                    new LambdaQueryWrapper<WorkoutExercise>()
                            .eq(WorkoutExercise::getWorkoutSessionId, session.getId())
                            .eq(exerciseId != null, WorkoutExercise::getExerciseId, exerciseId)
            );

            for (WorkoutExercise we : exercises) {
                List<WorkoutSet> sets = workoutSetMapper.selectList(
                        new LambdaQueryWrapper<WorkoutSet>()
                                .eq(WorkoutSet::getWorkoutExerciseId, we.getId())
                                .eq(WorkoutSet::getIsWarmup, false)
                );

                for (WorkoutSet set : sets) {
                    if (set.getReps() > 0 && set.getWeightKg().compareTo(BigDecimal.ZERO) > 0) {
                        int reps = Math.min(set.getReps(), 10);
                        BigDecimal oneRM = set.getWeightKg()
                                .multiply(BigDecimal.ONE.add(BigDecimal.valueOf(reps).divide(BigDecimal.valueOf(30), 4, RoundingMode.HALF_UP)))
                                .setScale(1, RoundingMode.HALF_UP);

                        result.add(new StrengthStatsResponse(
                                session.getStartedAt().toLocalDate().toString(),
                                oneRM, set.getWeightKg(), set.getReps()
                        ));
                    }
                }
            }
        }

        return result;
    }

    @Override
    public List<BodyMeasurement> getMeasurements(Long userId, LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusMonths(3);
        if (endDate == null) endDate = LocalDate.now();

        return measurementMapper.selectList(
                new LambdaQueryWrapper<BodyMeasurement>()
                        .eq(BodyMeasurement::getUserId, userId)
                        .ge(BodyMeasurement::getMeasuredAt, startDate)
                        .le(BodyMeasurement::getMeasuredAt, endDate)
                        .orderByAsc(BodyMeasurement::getMeasuredAt)
        );
    }
}
