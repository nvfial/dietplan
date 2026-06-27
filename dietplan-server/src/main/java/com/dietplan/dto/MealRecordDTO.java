package com.dietplan.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 餐次记录DTO
 */
@Data
public class MealRecordDTO {

    private String mealType;
    private String templateName;
    private BigDecimal calories;
    private BigDecimal protein;
    private BigDecimal sodium;
}
