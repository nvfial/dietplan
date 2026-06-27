package com.dietplan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 配餐模板表
 */
@Data
@TableName("meal_templates")
public class MealTemplate {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 模板名称 */
    private String name;

    /** 餐次：BREAKFAST/LUNCH/DINNER */
    private String mealType;

    /** 主食分类：RICE/BREAD/CHICKPEA/NONE */
    private String stapleCategory;

    /** 总热量(kcal) */
    private BigDecimal totalCalories;

    /** 总蛋白质(g) */
    private BigDecimal totalProtein;

    /** 总脂肪(g) */
    private BigDecimal totalFat;

    /** 总碳水(g) */
    private BigDecimal totalCarbs;

    /** 总钠(mg) */
    private BigDecimal totalSodium;

    /** 预处理步骤 */
    private String prepInstructions;

    /** 保存方式 */
    private String storageMethod;

    /** 加热规则 */
    private String heatingRule;

    /** 分装方案 */
    private String packMethod;

    /** 是否启用 */
    private Integer isActive;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
