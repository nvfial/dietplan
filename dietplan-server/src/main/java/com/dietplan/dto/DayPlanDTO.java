package com.dietplan.dto;

import lombok.Data;

import java.util.List;

/**
 * 某天计划DTO
 */
@Data
public class DayPlanDTO {

    private int dayOfWeek;
    private String dateStr;

    /** 午餐信息 */
    private MealPlanItem lunch;

    /** 晚餐信息 */
    private MealPlanItem dinner;
}
