package com.gymtracker.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gymtracker.model.dto.response.SessionDetailResponse;
import com.gymtracker.model.entity.WorkoutSession;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface WorkoutSessionService {

    Page<SessionDetailResponse> getSessions(Long userId, Integer page, Integer size, LocalDate startDate, LocalDate endDate);

    SessionDetailResponse getSession(Long userId, Long sessionId);

    WorkoutSession createSession(Long userId, String name, String notes, String startedAt);

    WorkoutSession updateSession(Long userId, Long sessionId, String name, String notes);

    void endSession(Long userId, Long sessionId, Integer durationMinutes);

    void deleteSession(Long userId, Long sessionId);

    SessionDetailResponse.ExerciseDetail addExercise(Long userId, Long sessionId, Long exerciseId);

    void removeExercise(Long userId, Long sessionId, Long workoutExerciseId);

    SessionDetailResponse.SetDetail addSet(Long userId, Long sessionId, Long workoutExerciseId,
                                           BigDecimal weightKg, Integer reps, BigDecimal rpe, Boolean isWarmup);

    SessionDetailResponse.SetDetail updateSet(Long userId, Long sessionId, Long workoutExerciseId, Long setId,
                                              BigDecimal weightKg, Integer reps, BigDecimal rpe, Boolean isWarmup, Integer setNumber);

    void deleteSet(Long userId, Long sessionId, Long workoutExerciseId, Long setId);

    void reorderExercises(Long userId, Long sessionId, java.util.List<java.util.Map<String, Object>> orderList);
}
