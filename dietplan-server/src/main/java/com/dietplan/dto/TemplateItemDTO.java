package com.dietplan.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 模板食材明细DTO
 */
@Data
public class TemplateItemDTO {

    private Long ingredientId;
    private String ingredientName;
    private String category;
    private Integer portionGrams;
    private BigDecimal calories;
    private BigDecimal protein;
    private BigDecimal fat;
    private BigDecimal carbs;
    private BigDecimal sodiumCorrected;
    private String processingNote;
}
