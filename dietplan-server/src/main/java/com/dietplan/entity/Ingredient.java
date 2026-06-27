package com.dietplan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 食材数据表
 */
@Data
@TableName("ingredients")
public class Ingredient {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 食材名称 */
    private String name;

    /** 分类：STAPLE/PROTEIN/VEGETABLE/SIDE */
    private String category;

    /** 每100g热量(kcal) */
    private BigDecimal calories;

    /** 每100g蛋白质(g) */
    private BigDecimal protein;

    /** 每100g脂肪(g) */
    private BigDecimal fat;

    /** 每100g碳水(g) */
    private BigDecimal carbs;

    /** 原始钠含量(mg/100g) */
    private BigDecimal sodiumRaw;

    /** 校正后钠含量(mg/100g) */
    private BigDecimal sodiumCorrected;

    /** GI值 */
    private Integer giValue;

    /** 是否禁用：0-允许 1-禁用 */
    private Integer isForbidden;

    /** 适用餐次：LUNCH/DINNER/BOTH */
    private String applicableMeal;

    /** 处理方式 */
    private String processingNote;

    /** 单餐标准分量(克) */
    private Integer standardPortion;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
