package com.gymtracker.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gymtracker.model.entity.WorkoutSet;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WorkoutSetMapper extends BaseMapper<WorkoutSet> {
}
