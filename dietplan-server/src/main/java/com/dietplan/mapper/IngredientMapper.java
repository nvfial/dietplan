package com.dietplan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dietplan.entity.Ingredient;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface IngredientMapper extends BaseMapper<Ingredient> {
}
