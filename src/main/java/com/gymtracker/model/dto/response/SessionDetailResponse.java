package com.gymtracker.model.dto.response;

import com.gymtracker.model.entity.WorkoutSession;
import com.gymtracker.model.entity.WorkoutExercise;
import com.gymtracker.model.entity.WorkoutSet;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class SessionDetailResponse {

    private Long id;
    private Long userId;
    private String name;
    private String notes;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private LocalDateTime createdAt;
    private List<ExerciseDetail> exercises;

    public static SessionDetailResponse fromEntity(WorkoutSession session,
                                                    List<WorkoutExercise> exercises,
                                                    List<WorkoutSet> allSets,
                                                    java.util.Map<Long, String> exerciseNames) {
        SessionDetailResponse resp = new SessionDetailResponse();
        resp.id = session.getId();
        resp.userId = session.getUserId();
        resp.name = session.getName();
        resp.notes = session.getNotes();
        resp.startedAt = session.getStartedAt();
        resp.endedAt = session.getEndedAt();
        resp.createdAt = session.getCreatedAt();

        resp.exercises = exercises.stream().map(we -> {
            ExerciseDetail ed = new ExerciseDetail();
            ed.id = we.getId();
            ed.exerciseId = we.getExerciseId();
            ed.exerciseName = exerciseNames.getOrDefault(we.getExerciseId(), "未知动作");
            ed.sortOrder = we.getSortOrder();
            ed.notes = we.getNotes();

            ed.sets = allSets.stream()
                    .filter(s -> s.getWorkoutExerciseId().equals(we.getId()))
                    .map(s -> {
                        SetDetail sd = new SetDetail();
                        sd.id = s.getId();
                        sd.setNumber = s.getSetNumber();
                        sd.weightKg = s.getWeightKg();
                        sd.reps = s.getReps();
                        sd.rpe = s.getRpe();
                        sd.isWarmup = s.getIsWarmup();
                        return sd;
                    })
                    .toList();
            return ed;
        }).toList();

        return resp;
    }

    public static class ExerciseDetail {
        public Long id;
        public Long exerciseId;
        public String exerciseName;
        public Integer sortOrder;
        public String notes;
        public List<SetDetail> sets;
    }

    public static class SetDetail {
        public Long id;
        public Integer setNumber;
        public BigDecimal weightKg;
        public Integer reps;
        public BigDecimal rpe;
        public Boolean isWarmup;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getEndedAt() { return endedAt; }
    public void setEndedAt(LocalDateTime endedAt) { this.endedAt = endedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<ExerciseDetail> getExercises() { return exercises; }
    public void setExercises(List<ExerciseDetail> exercises) { this.exercises = exercises; }
}
