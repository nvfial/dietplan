package com.dietplan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dietplan.entity.MealTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MealTemplateMapper extends BaseMapper<MealTemplate> {

    /** 按餐次和主食分类查询启用的模板 */
    @Select("SELECT * FROM meal_templates WHERE meal_type = #{mealType} AND staple_category = #{stapleCategory} AND is_active = 1")
    List<MealTemplate> selectByMealTypeAndStaple(String mealType, String stapleCategory);

    /** 查询所有启用午餐模板 */
    @Select("SELECT * FROM meal_templates WHERE meal_type = 'LUNCH' AND is_active = 1")
    List<MealTemplate> selectActiveLunches();
}
