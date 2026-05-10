package com.gymtracker.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;

@TableName("workout_exercises")
public class WorkoutExercise {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long workoutSessionId;
    private Long exerciseId;
    private Integer sortOrder;
    private String notes;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getWorkoutSessionId() { return workoutSessionId; }
    public void setWorkoutSessionId(Long workoutSessionId) { this.workoutSessionId = workoutSessionId; }

    public Long getExerciseId() { return exerciseId; }
    public void setExerciseId(Long exerciseId) { this.exerciseId = exerciseId; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
