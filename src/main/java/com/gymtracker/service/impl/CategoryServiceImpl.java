package com.gymtracker.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gymtracker.common.BusinessException;
import com.gymtracker.mapper.CategoryMapper;
import com.gymtracker.mapper.ExerciseMapper;
import com.gymtracker.model.entity.Category;
import com.gymtracker.model.entity.Exercise;
import com.gymtracker.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final ExerciseMapper exerciseMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper, ExerciseMapper exerciseMapper) {
        this.categoryMapper = categoryMapper;
        this.exerciseMapper = exerciseMapper;
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder)
        );
    }

    @Override
    public Category getCategory(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        return category;
    }

    @Override
    @Transactional
    public Category createCategory(Category category) {
        categoryMapper.insert(category);
        return category;
    }

    @Override
    @Transactional
    public Category updateCategory(Long id, Category category) {
        Category existing = categoryMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "分类不存在");
        }
        category.setId(id);
        categoryMapper.updateById(category);
        return categoryMapper.selectById(id);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category existing = categoryMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(404, "分类不存在");
        }
        long count = exerciseMapper.selectCount(
                new LambdaQueryWrapper<Exercise>().eq(Exercise::getCategoryId, id)
        );
        if (count > 0) {
            throw new BusinessException(400, "该分类下还有动作，无法删除");
        }
        categoryMapper.deleteById(id);
    }
}
