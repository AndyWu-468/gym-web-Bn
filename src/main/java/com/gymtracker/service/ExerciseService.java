package com.gymtracker.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gymtracker.model.dto.response.ExerciseResponse;
import com.gymtracker.model.entity.Exercise;

public interface ExerciseService {

    Page<ExerciseResponse> getExercises(Integer page, Integer size, Long categoryId, String search);

    ExerciseResponse getExercise(Long id);

    Exercise createExercise(Exercise exercise);

    Exercise updateExercise(Long id, Exercise exercise);

    void deleteExercise(Long id);
}
