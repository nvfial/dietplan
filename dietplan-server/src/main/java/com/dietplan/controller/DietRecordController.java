package com.dietplan.controller;

import com.dietplan.dto.DailyDashboardDTO;
import com.dietplan.dto.R;
import com.dietplan.service.DietRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * 饮食记录 & 数据看板控制器
 */
@RestController
@RequestMapping("/records")
@RequiredArgsConstructor
public class DietRecordController {

    private final DietRecordService dietRecordService;

    /** 标记某餐已食用 */
    @PostMapping("/{planId}/consume")
    public R<Void> recordMeal(@PathVariable Long planId) {
        dietRecordService.recordMeal(planId);
        return R.ok();
    }

    /** 获取每日看板数据 */
    @GetMapping("/dashboard")
    public R<DailyDashboardDTO> getDailyDashboard(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return R.ok(dietRecordService.getDailyDashboard(date));
    }
}
