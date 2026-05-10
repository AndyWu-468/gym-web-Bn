package com.gymtracker.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gymtracker.common.BusinessException;
import com.gymtracker.mapper.CategoryMapper;
import com.gymtracker.mapper.ExerciseMapper;
import com.gymtracker.model.dto.response.ExerciseResponse;
import com.gymtracker.model.entity.Category;
import com.gymtracker.model.entity.Exercise;
import com.gymtracker.service.ExerciseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ExerciseServiceImpl implements ExerciseService {

    private final ExerciseMapper exerciseMapper;
    private final CategoryMapper categoryMapper;

    public ExerciseServiceImpl(ExerciseMapper exerciseMapper, CategoryMapper categoryMapper) {
        this.exerciseMapper = exerciseMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public Page<ExerciseResponse> getExercises(Integer page, Integer size, Long categoryId, String search) {
        LambdaQueryWrapper<Exercise> wrapper = new LambdaQueryWrapper<>();
        if (categoryId != null) {
            wrapper.eq(Exercise::getCategoryId, categoryId);
        }
        if (StringUtils.hasText(search)) {
            wrapper.like(Exercise::getName, search);
        }
        wrapper.orderByAsc(Exercise::getName);

        Page<Exercise> entityPage = exerciseMapper.selectPage(Page.of(page, size), wrapper);

        return (Page<ExerciseResponse>) entityPage.convert(exercise -> {
            Category category = categoryMapper.selectById(exercise.getCategoryId());
            return ExerciseResponse.fromEntity(exercise, category != null ? category.getName() : null);
        });
    }

    @Override
    public ExerciseResponse getExercise(Long id) {
        Exercise exercise = exerciseMapper.selectById(id);
        if (exercise == null) {
            throw new BusinessException(404, "动作不存在");
        }
        Category category = categoryMapper.selectById(exercise.getCategoryId());
        return ExerciseResponse.fromEntity(exercise, category != null ? category.getName() : null);
    }

    @Override
    @Transactional
    public Exercise createExercise(Exercise exercise) {
        exerciseMapper.insert(exercise);
        return exercise;
    }

    @Override
    @Transactional
    public Exercise updateExercise(Long id, Exercise exercise) {
        Exercise existing = exerciseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "动作不存在");
        }
        exercise.setId(id);
        exerciseMapper.updateById(exercise);
        return exerciseMapper.selectById(id);
    }

    @Override
    @Transactional
    public void deleteExercise(Long id) {
        Exercise existing = exerciseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "动作不存在");
        }
        exerciseMapper.deleteById(id);
    }
}
