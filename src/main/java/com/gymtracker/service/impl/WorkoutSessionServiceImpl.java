package com.gymtracker.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gymtracker.common.BusinessException;
import com.gymtracker.mapper.*;
import com.gymtracker.model.dto.response.SessionDetailResponse;
import com.gymtracker.model.entity.*;
import com.gymtracker.service.WorkoutSessionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorkoutSessionServiceImpl implements WorkoutSessionService {

    private static final Logger log = LoggerFactory.getLogger(WorkoutSessionServiceImpl.class);

    private final WorkoutSessionMapper sessionMapper;
    private final WorkoutExerciseMapper workoutExerciseMapper;
    private final WorkoutSetMapper workoutSetMapper;
    private final ExerciseMapper exerciseMapper;

    public WorkoutSessionServiceImpl(WorkoutSessionMapper sessionMapper,
                                     WorkoutExerciseMapper workoutExerciseMapper,
                                     WorkoutSetMapper workoutSetMapper,
                                     ExerciseMapper exerciseMapper) {
        this.sessionMapper = sessionMapper;
        this.workoutExerciseMapper = workoutExerciseMapper;
        this.workoutSetMapper = workoutSetMapper;
        this.exerciseMapper = exerciseMapper;
    }

    @Override
    public Page<SessionDetailResponse> getSessions(Long userId, Integer page, Integer size,
                                                    LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<WorkoutSession> wrapper = new LambdaQueryWrapper<WorkoutSession>()
                .eq(WorkoutSession::getUserId, userId)
                .orderByDesc(WorkoutSession::getStartedAt);

        if (startDate != null) wrapper.ge(WorkoutSession::getStartedAt, startDate.atStartOfDay());
        if (endDate != null) wrapper.le(WorkoutSession::getStartedAt, endDate.plusDays(1).atStartOfDay());

        Page<WorkoutSession> entityPage = sessionMapper.selectPage(Page.of(page, size), wrapper);

        return (Page<SessionDetailResponse>) entityPage.convert(session -> buildSessionDetail(session));
    }

    @Override
    public SessionDetailResponse getSession(Long userId, Long sessionId) {
        WorkoutSession session = getSessionOrThrow(userId, sessionId);
        return buildSessionDetail(session);
    }

    @Override
    @Transactional
    public WorkoutSession createSession(Long userId, String name, String notes, String startedAt) {
        WorkoutSession session = new WorkoutSession();
        session.setUserId(userId);
        session.setName(name);
        session.setNotes(notes);
        if (startedAt != null && !startedAt.isEmpty()) {
            session.setStartedAt(LocalDateTime.parse(startedAt));
        } else {
            session.setStartedAt(LocalDateTime.now());
        }
        sessionMapper.insert(session);

        log.info("Created workout session {} for user {}", session.getId(), userId);
        return session;
    }

    @Override
    @Transactional
    public WorkoutSession updateSession(Long userId, Long sessionId, String name, String notes) {
        WorkoutSession session = getSessionOrThrow(userId, sessionId);
        if (name != null) session.setName(name);
        if (notes != null) session.setNotes(notes);
        sessionMapper.updateById(session);
        return session;
    }

    @Override
    @Transactional
    public void endSession(Long userId, Long sessionId, Integer durationMinutes) {
        WorkoutSession session = getSessionOrThrow(userId, sessionId);
        if (session.getEndedAt() != null) {
            throw new BusinessException(400, "训练已结束");
        }
        if (durationMinutes != null && durationMinutes > 0) {
            session.setEndedAt(session.getStartedAt().plusMinutes(durationMinutes));
        } else {
            session.setEndedAt(LocalDateTime.now());
        }
        sessionMapper.updateById(session);
        log.info("Ended workout session {}", sessionId);
    }

    @Override
    @Transactional
    public void deleteSession(Long userId, Long sessionId) {
        getSessionOrThrow(userId, sessionId);
        List<WorkoutExercise> exercises = workoutExerciseMapper.selectList(
                new LambdaQueryWrapper<WorkoutExercise>()
                        .eq(WorkoutExercise::getWorkoutSessionId, sessionId));
        if (!exercises.isEmpty()) {
            List<Long> exerciseIds = exercises.stream().map(WorkoutExercise::getId).toList();
            workoutSetMapper.delete(new LambdaQueryWrapper<WorkoutSet>()
                    .in(WorkoutSet::getWorkoutExerciseId, exerciseIds));
        }
        workoutExerciseMapper.delete(new LambdaQueryWrapper<WorkoutExercise>()
                .eq(WorkoutExercise::getWorkoutSessionId, sessionId));
        sessionMapper.deleteById(sessionId);
    }

    @Override
    @Transactional
    public SessionDetailResponse.ExerciseDetail addExercise(Long userId, Long sessionId, Long exerciseId) {
        WorkoutSession session = getSessionOrThrow(userId, sessionId);
        if (session.getEndedAt() != null) throw new BusinessException(400, "训练已结束");

        Exercise exercise = exerciseMapper.selectById(exerciseId);
        if (exercise == null) throw new BusinessException(404, "动作不存在");

        Integer maxOrder = workoutExerciseMapper.selectList(
                new LambdaQueryWrapper<WorkoutExercise>()
                        .eq(WorkoutExercise::getWorkoutSessionId, sessionId)
        ).stream().mapToInt(WorkoutExercise::getSortOrder).max().orElse(-1);

        WorkoutExercise we = new WorkoutExercise();
        we.setWorkoutSessionId(sessionId);
        we.setExerciseId(exerciseId);
        we.setSortOrder(maxOrder + 1);
        workoutExerciseMapper.insert(we);

        SessionDetailResponse.ExerciseDetail ed = new SessionDetailResponse.ExerciseDetail();
        ed.id = we.getId();
        ed.exerciseId = exerciseId;
        ed.exerciseName = exercise.getName();
        ed.sortOrder = we.getSortOrder();
        ed.sets = Collections.emptyList();
        return ed;
    }

    @Override
    @Transactional
    public void removeExercise(Long userId, Long sessionId, Long workoutExerciseId) {
        getSessionOrThrow(userId, sessionId);
        workoutSetMapper.delete(new LambdaQueryWrapper<WorkoutSet>()
                .eq(WorkoutSet::getWorkoutExerciseId, workoutExerciseId));
        workoutExerciseMapper.deleteById(workoutExerciseId);
    }

    @Override
    @Transactional
    public SessionDetailResponse.SetDetail addSet(Long userId, Long sessionId, Long workoutExerciseId,
                                                   BigDecimal weightKg, Integer reps, BigDecimal rpe, Boolean isWarmup) {
        getSessionOrThrow(userId, sessionId);
        WorkoutExercise we = workoutExerciseMapper.selectById(workoutExerciseId);
        if (we == null) throw new BusinessException(404, "训练动作不存在");

        int maxSetNum = workoutSetMapper.selectList(
                new LambdaQueryWrapper<WorkoutSet>()
                        .eq(WorkoutSet::getWorkoutExerciseId, workoutExerciseId)
        ).stream().mapToInt(WorkoutSet::getSetNumber).max().orElse(0);

        WorkoutSet set = new WorkoutSet();
        set.setWorkoutExerciseId(workoutExerciseId);
        set.setSetNumber(maxSetNum + 1);
        set.setWeightKg(weightKg != null ? weightKg : BigDecimal.ZERO);
        set.setReps(reps != null ? reps : 0);
        set.setRpe(rpe);
        set.setIsWarmup(isWarmup != null ? isWarmup : false);
        workoutSetMapper.insert(set);

        SessionDetailResponse.SetDetail sd = new SessionDetailResponse.SetDetail();
        sd.id = set.getId();
        sd.setNumber = set.getSetNumber();
        sd.weightKg = set.getWeightKg();
        sd.reps = set.getReps();
        sd.rpe = set.getRpe();
        sd.isWarmup = set.getIsWarmup();
        return sd;
    }

    @Override
    @Transactional
    public SessionDetailResponse.SetDetail updateSet(Long userId, Long sessionId, Long workoutExerciseId,
                                                      Long setId, BigDecimal weightKg, Integer reps,
                                                      BigDecimal rpe, Boolean isWarmup, Integer setNumber) {
        getSessionOrThrow(userId, sessionId);
        WorkoutSet set = workoutSetMapper.selectById(setId);
        if (set == null) throw new BusinessException(404, "组不存在");

        if (weightKg != null) set.setWeightKg(weightKg);
        if (reps != null) set.setReps(reps);
        if (rpe != null) set.setRpe(rpe);
        if (isWarmup != null) set.setIsWarmup(isWarmup);
        if (setNumber != null) set.setSetNumber(setNumber);
        workoutSetMapper.updateById(set);

        SessionDetailResponse.SetDetail sd = new SessionDetailResponse.SetDetail();
        sd.id = set.getId();
        sd.setNumber = set.getSetNumber();
        sd.weightKg = set.getWeightKg();
        sd.reps = set.getReps();
        sd.rpe = set.getRpe();
        sd.isWarmup = set.getIsWarmup();
        return sd;
    }

    @Override
    @Transactional
    public void deleteSet(Long userId, Long sessionId, Long workoutExerciseId, Long setId) {
        getSessionOrThrow(userId, sessionId);
        workoutSetMapper.deleteById(setId);
    }

    @Override
    @Transactional
    public void reorderExercises(Long userId, Long sessionId, List<Map<String, Object>> orderList) {
        getSessionOrThrow(userId, sessionId);
        for (Map<String, Object> item : orderList) {
            Long id = ((Number) item.get("id")).longValue();
            Integer sortOrder = ((Number) item.get("sortOrder")).intValue();
            WorkoutExercise we = workoutExerciseMapper.selectById(id);
            if (we != null) {
                we.setSortOrder(sortOrder);
                workoutExerciseMapper.updateById(we);
            }
        }
    }

    private WorkoutSession getSessionOrThrow(Long userId, Long sessionId) {
        WorkoutSession session = sessionMapper.selectById(sessionId);
        if (session == null) throw new BusinessException(404, "训练记录不存在");
        if (!session.getUserId().equals(userId)) throw new BusinessException(403, "无权操作");
        return session;
    }

    private SessionDetailResponse buildSessionDetail(WorkoutSession session) {
        List<WorkoutExercise> exercises = workoutExerciseMapper.selectList(
                new LambdaQueryWrapper<WorkoutExercise>()
                        .eq(WorkoutExercise::getWorkoutSessionId, session.getId())
                        .orderByAsc(WorkoutExercise::getSortOrder)
        );

        List<Long> workoutExerciseIds = exercises.stream().map(WorkoutExercise::getId).toList();
        List<WorkoutSet> allSets = workoutExerciseIds.isEmpty() ? Collections.emptyList() :
                workoutSetMapper.selectList(
                        new LambdaQueryWrapper<WorkoutSet>()
                                .in(WorkoutSet::getWorkoutExerciseId, workoutExerciseIds)
                                .orderByAsc(WorkoutSet::getSetNumber)
                );

        List<Long> exerciseIds = exercises.stream().map(WorkoutExercise::getExerciseId).distinct().toList();
        Map<Long, String> exerciseNames = exerciseIds.isEmpty() ? Collections.emptyMap() :
                exerciseMapper.selectBatchIds(exerciseIds).stream()
                        .collect(Collectors.toMap(Exercise::getId, Exercise::getName));

        return SessionDetailResponse.fromEntity(session, exercises, allSets, exerciseNames);
    }
}
