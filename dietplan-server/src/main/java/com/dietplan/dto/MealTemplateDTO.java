package com.dietplan.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 配餐模板完整DTO（含食材明细）
 */
@Data
public class MealTemplateDTO {

    private Long id;
    private String name;
    private String mealType;
    private String stapleCategory;
    private BigDecimal totalCalories;
    private BigDecimal totalProtein;
    private BigDecimal totalFat;
    private BigDecimal totalCarbs;
    private BigDecimal totalSodium;
    private String prepInstructions;
    private String storageMethod;
    private String heatingRule;
    private String packMethod;

    /** 食材明细列表 */
    private List<TemplateItemDTO> items;
}
