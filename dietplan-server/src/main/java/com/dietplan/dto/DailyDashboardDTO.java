package com.dietplan.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 每日饮食看板DTO
 */
@Data
public class DailyDashboardDTO {

    private LocalDate date;

    /** 每日目标 */
    private Integer targetCalories;
    private BigDecimal targetProtein;
    private Integer maxSodium;

    /** 实际摄入 */
    private BigDecimal actualCalories;
    private BigDecimal actualProtein;
    private BigDecimal actualFat;
    private BigDecimal actualCarbs;
    private BigDecimal actualSodium;

    /** 完成率 */
    private BigDecimal calorieRate;
    private BigDecimal proteinRate;
    private BigDecimal sodiumRate;

    /** 热量缺口 */
    private BigDecimal calorieGap;

    /** 预警列表 */
    private List<AlertDTO> alerts;

    /** 当日餐次明细 */
    private List<MealRecordDTO> meals;
}
