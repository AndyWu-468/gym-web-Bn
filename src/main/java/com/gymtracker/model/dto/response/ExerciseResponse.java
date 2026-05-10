package com.gymtracker.model.dto.response;

import com.gymtracker.model.entity.Exercise;

import java.time.LocalDateTime;

public class ExerciseResponse {

    private Long id;
    private String name;
    private Long categoryId;
    private String categoryName;
    private String description;
    private String muscleGroup;
    private String equipmentNeeded;
    private String instructions;
    private String imageKey;
    private String imageUrl;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ExerciseResponse fromEntity(Exercise exercise, String categoryName) {
        ExerciseResponse resp = new ExerciseResponse();
        resp.id = exercise.getId();
        resp.name = exercise.getName();
        resp.categoryId = exercise.getCategoryId();
        resp.categoryName = categoryName;
        resp.description = exercise.getDescription();
        resp.muscleGroup = exercise.getMuscleGroup();
        resp.equipmentNeeded = exercise.getEquipmentNeeded();
        resp.instructions = exercise.getInstructions();
        resp.imageKey = exercise.getImageKey();
        resp.isActive = exercise.getIsActive();
        resp.createdAt = exercise.getCreatedAt();
        resp.updatedAt = exercise.getUpdatedAt();
        return resp;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getMuscleGroup() { return muscleGroup; }
    public void setMuscleGroup(String muscleGroup) { this.muscleGroup = muscleGroup; }
    public String getEquipmentNeeded() { return equipmentNeeded; }
    public void setEquipmentNeeded(String equipmentNeeded) { this.equipmentNeeded = equipmentNeeded; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    public String getImageKey() { return imageKey; }
    public void setImageKey(String imageKey) { this.imageKey = imageKey; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
