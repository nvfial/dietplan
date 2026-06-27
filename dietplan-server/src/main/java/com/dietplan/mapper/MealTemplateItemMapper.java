package com.dietplan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dietplan.entity.MealTemplateItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MealTemplateItemMapper extends BaseMapper<MealTemplateItem> {

    /** 根据模板ID查询食材明细 */
    @Select("SELECT mti.*, i.name as ingredient_name, i.category, i.processing_note " +
            "FROM meal_template_items mti " +
            "JOIN ingredients i ON mti.ingredient_id = i.id " +
            "WHERE mti.template_id = #{templateId} ORDER BY mti.sort_order")
    List<MealTemplateItem> selectByTemplateId(Long templateId);
}
