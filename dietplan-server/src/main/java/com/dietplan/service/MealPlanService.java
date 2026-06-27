package com.dietplan.service;

import com.dietplan.dto.WeeklyPlanDTO;

import java.time.LocalDate;

/**
 * 每周配餐计划服务
 */
public interface MealPlanService {

    /** 生成指定周的配餐计划（若已存在则返回已有） */
    WeeklyPlanDTO generateWeeklyPlan(LocalDate weekStart);

    /** 获取指定周计划 */
    WeeklyPlanDTO getWeeklyPlan(LocalDate weekStart);

    /** 手动替换某天某餐的模板 */
    void replaceMeal(Long planId, Long newTemplateId);

    /** 锁定/解锁某天的配餐 */
    void toggleLock(Long planId, boolean locked);
}
