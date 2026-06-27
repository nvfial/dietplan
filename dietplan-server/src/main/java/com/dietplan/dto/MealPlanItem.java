package com.dietplan.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 单个餐次计划DTO
 */
@Data
public class MealPlanItem {

    private Long planId;
    private Long templateId;
    private String templateName;
    private String stapleCategory;
    private BigDecimal totalCalories;
    private BigDecimal totalProtein;
    private BigDecimal totalSodium;
    private String prepInstructions;
    private String storageMethod;
    private String heatingRule;
    private String packMethod;
    private boolean isLocked;
    private boolean isConsumed;

    private List<TemplateItemDTO> items;
}
