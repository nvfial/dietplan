package com.dietplan.service;

import com.dietplan.dto.DailyDashboardDTO;

import java.time.LocalDate;

/**
 * 饮食记录服务
 */
public interface DietRecordService {

    /** 记录某一餐已食用 */
    void recordMeal(Long planId);

    /** 获取每日看板数据 */
    DailyDashboardDTO getDailyDashboard(LocalDate date);
}
