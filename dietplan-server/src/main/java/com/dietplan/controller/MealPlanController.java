package com.dietplan.controller;

import com.dietplan.dto.R;
import com.dietplan.dto.WeeklyPlanDTO;
import com.dietplan.service.MealPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 配餐计划控制器
 */
@RestController
@RequestMapping("/plans")
@RequiredArgsConstructor
public class MealPlanController {

    private final MealPlanService mealPlanService;

    /**
     * 生成/获取指定周的配餐计划
     * @param weekStart 周一日期，格式yyyy-MM-dd
     */
    @GetMapping("/weekly")
    public R<WeeklyPlanDTO> getWeeklyPlan(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {
        return R.ok(mealPlanService.getWeeklyPlan(weekStart));
    }

    /** 生成新一周计划（覆盖已有） */
    @PostMapping("/weekly/generate")
    public R<WeeklyPlanDTO> generateWeeklyPlan(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart) {
        return R.ok(mealPlanService.generateWeeklyPlan(weekStart));
    }

    /** 手动替换某餐 */
    @PutMapping("/{planId}/replace")
    public R<Void> replaceMeal(@PathVariable Long planId, @RequestParam Long newTemplateId) {
        mealPlanService.replaceMeal(planId, newTemplateId);
        return R.ok();
    }

    /** 锁定/解锁某餐 */
    @PutMapping("/{planId}/lock")
    public R<Void> toggleLock(@PathVariable Long planId, @RequestParam boolean locked) {
        mealPlanService.toggleLock(planId, locked);
        return R.ok();
    }
}
