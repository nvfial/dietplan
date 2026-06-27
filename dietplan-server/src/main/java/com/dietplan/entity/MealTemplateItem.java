package com.dietplan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 配餐模板食材明细表
 */
@Data
@TableName("meal_template_items")
public class MealTemplateItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 模板ID */
    private Long templateId;

    /** 食材ID */
    private Long ingredientId;

    /** 本餐分量(克) */
    private Integer portionGrams;

    /** 排序 */
    private Integer sortOrder;
}
