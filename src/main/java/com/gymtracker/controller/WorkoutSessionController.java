package com.gymtracker.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gymtracker.common.PageResult;
import com.gymtracker.common.Result;
import com.gymtracker.model.dto.request.*;
import com.gymtracker.model.dto.response.SessionDetailResponse;
import com.gymtracker.model.entity.WorkoutSession;
import com.gymtracker.service.WorkoutSessionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sessions")
public class WorkoutSessionController {

    private final WorkoutSessionService sessionService;

    public WorkoutSessionController(WorkoutSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping
    public Result<PageResult<SessionDetailResponse>> getSessions(
            Authentication authentication,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long userId = Long.valueOf(authentication.getName());
        Page<SessionDetailResponse> result = sessionService.getSessions(userId, page, size, startDate, endDate);
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    @GetMapping("/{id}")
    public Result<SessionDetailResponse> getSession(Authentication authentication, @PathVariable Long id) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(sessionService.getSession(userId, id));
    }

    @PostMapping
    public Result<WorkoutSession> createSession(Authentication authentication,
                                                 @RequestBody SessionCreateRequest request) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(sessionService.createSession(userId,
                request.getName(), request.getNotes(), request.getStartedAt()));
    }

    @PutMapping("/{id}")
    public Result<WorkoutSession> updateSession(Authentication authentication, @PathVariable Long id,
                                                 @RequestBody Map<String, String> body) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(sessionService.updateSession(userId, id,
                body.get("name"), body.get("notes")));
    }

    @PutMapping("/{id}/end")
    public Result<Void> endSession(Authentication authentication, @PathVariable Long id,
                                    @RequestBody(required = false) Map<String, Object> body) {
        Long userId = Long.valueOf(authentication.getName());
        Integer durationMinutes = null;
        if (body != null && body.get("durationMinutes") != null) {
            durationMinutes = ((Number) body.get("durationMinutes")).intValue();
        }
        sessionService.endSession(userId, id, durationMinutes);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteSession(Authentication authentication, @PathVariable Long id) {
        Long userId = Long.valueOf(authentication.getName());
        sessionService.deleteSession(userId, id);
        return Result.success();
    }

    @PostMapping("/{sessionId}/exercises")
    public Result<SessionDetailResponse.ExerciseDetail> addExercise(
            Authentication authentication, @PathVariable Long sessionId,
            @RequestBody AddExerciseRequest request) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(sessionService.addExercise(userId, sessionId, request.getExerciseId()));
    }

    @DeleteMapping("/{sessionId}/exercises/{exerciseId}")
    public Result<Void> removeExercise(Authentication authentication,
                                        @PathVariable Long sessionId,
                                        @PathVariable Long exerciseId) {
        Long userId = Long.valueOf(authentication.getName());
        sessionService.removeExercise(userId, sessionId, exerciseId);
        return Result.success();
    }

    @PostMapping("/{sessionId}/exercises/{exerciseId}/sets")
    public Result<SessionDetailResponse.SetDetail> addSet(
            Authentication authentication, @PathVariable Long sessionId,
            @PathVariable Long exerciseId, @RequestBody UpdateSetRequest request) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(sessionService.addSet(userId, sessionId, exerciseId,
                request.getWeightKg(), request.getReps(), request.getRpe(), request.getIsWarmup()));
    }

    @PutMapping("/{sessionId}/exercises/{exerciseId}/sets/{setId}")
    public Result<SessionDetailResponse.SetDetail> updateSet(
            Authentication authentication, @PathVariable Long sessionId,
            @PathVariable Long exerciseId, @PathVariable Long setId,
            @RequestBody UpdateSetRequest request) {
        Long userId = Long.valueOf(authentication.getName());
        return Result.success(sessionService.updateSet(userId, sessionId, exerciseId, setId,
                request.getWeightKg(), request.getReps(), request.getRpe(),
                request.getIsWarmup(), request.getSetNumber()));
    }

    @DeleteMapping("/{sessionId}/exercises/{exerciseId}/sets/{setId}")
    public Result<Void> deleteSet(Authentication authentication,
                                   @PathVariable Long sessionId,
                                   @PathVariable Long exerciseId,
                                   @PathVariable Long setId) {
        Long userId = Long.valueOf(authentication.getName());
        sessionService.deleteSet(userId, sessionId, exerciseId, setId);
        return Result.success();
    }

    @PutMapping("/{sessionId}/exercises/reorder")
    public Result<Void> reorderExercises(Authentication authentication,
                                          @PathVariable Long sessionId,
                                          @RequestBody List<Map<String, Object>> orderList) {
        Long userId = Long.valueOf(authentication.getName());
        sessionService.reorderExercises(userId, sessionId, orderList);
        return Result.success();
    }
}
