package com.gymtracker.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gymtracker.common.Result;
import com.gymtracker.common.PageResult;
import com.gymtracker.model.dto.response.ExerciseResponse;
import com.gymtracker.model.entity.Exercise;
import com.gymtracker.service.ExerciseService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exercises")
public class ExerciseController {

    private final ExerciseService exerciseService;

    public ExerciseController(ExerciseService exerciseService) {
        this.exerciseService = exerciseService;
    }

    @GetMapping
    public Result<PageResult<ExerciseResponse>> getExercises(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search) {
        Page<ExerciseResponse> result = exerciseService.getExercises(page, size, categoryId, search);
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    @GetMapping("/{id}")
    public Result<ExerciseResponse> getExercise(@PathVariable Long id) {
        return Result.success(exerciseService.getExercise(id));
    }

    @PostMapping
    public Result<Exercise> createExercise(@RequestBody Exercise exercise) {
        return Result.success(exerciseService.createExercise(exercise));
    }

    @PutMapping("/{id}")
    public Result<Exercise> updateExercise(@PathVariable Long id, @RequestBody Exercise exercise) {
        return Result.success(exerciseService.updateExercise(id, exercise));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteExercise(@PathVariable Long id) {
        exerciseService.deleteExercise(id);
        return Result.success();
    }
}
