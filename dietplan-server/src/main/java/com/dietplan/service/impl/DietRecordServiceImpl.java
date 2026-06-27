package com.dietplan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dietplan.dto.*;
import com.dietplan.entity.*;
import com.dietplan.mapper.*;
import com.dietplan.service.DietRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/**
 * 饮食记录服务实现
 * 核心：记录饮食 + 看板分析 + 智能预警
 */
@Service
@RequiredArgsConstructor
public class DietRecordServiceImpl implements DietRecordService {

    private final DailyDietRecordMapper dietRecordMapper;
    private final WeeklyPlanMapper weeklyPlanMapper;
    private final MealTemplateMapper mealTemplateMapper;
    private final UserProfileMapper userProfileMapper;
    private final AlertLogMapper alertLogMapper;

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Override
    public void recordMeal(Long planId) {
        // 从计划中找到对应的模板
        WeeklyPlan plan = weeklyPlanMapper.selectById(planId);
        if (plan == null) return;

        MealTemplate template = mealTemplateMapper.selectById(plan.getTemplateId());
        if (template == null) return;

        // 标记已食用
        plan.setIsConsumed(1);
        weeklyPlanMapper.updateById(plan);

        // 计算实际摄入
        LocalDate date = plan.getWeekStartDate().plusDays(plan.getDayOfWeek() - 1);

        // 创建饮食记录
        DailyDietRecord record = new DailyDietRecord();
        record.setRecordDate(date);
        record.setMealType(plan.getMealType());
        record.setTemplateId(template.getId());
        record.setActualCalories(template.getTotalCalories());
        record.setActualProtein(template.getTotalProtein());
        record.setActualFat(template.getTotalFat());
        record.setActualCarbs(template.getTotalCarbs());
        record.setActualSodium(template.getTotalSodium());
        record.setIsSodiumExceeded(0);
        record.setIsProteinLow(0);
        record.setNotes("");

        // 检查是否已存在该日该餐记录
        DailyDietRecord existing = dietRecordMapper.selectOne(
                new LambdaQueryWrapper<DailyDietRecord>()
                        .eq(DailyDietRecord::getRecordDate, date)
                        .eq(DailyDietRecord::getMealType, plan.getMealType())
        );

        if (existing != null) {
            record.setId(existing.getId());
            dietRecordMapper.updateById(record);
        } else {
            dietRecordMapper.insert(record);
        }

        // 记录后触发预警检测
        checkAlerts(date);
    }

    @Override
    public DailyDashboardDTO getDailyDashboard(LocalDate date) {
        DailyDashboardDTO dto = new DailyDashboardDTO();
        dto.setDate(date);

        // 获取用户目标
        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<>());
        if (profile == null) {
            // 默认值
            dto.setTargetCalories(1750);
            dto.setTargetProtein(new BigDecimal("110"));
            dto.setMaxSodium(2000);
        } else {
            dto.setTargetCalories(profile.getTargetCalories());
            dto.setTargetProtein(profile.getTargetProteinG());
            dto.setMaxSodium(profile.getMaxSodiumMg());
        }

        // 查询当日记录
        List<DailyDietRecord> records = dietRecordMapper.selectList(
                new LambdaQueryWrapper<DailyDietRecord>()
                        .eq(DailyDietRecord::getRecordDate, date)
        );

        // 计算汇总
        BigDecimal totalCal = BigDecimal.ZERO;
        BigDecimal totalProtein = BigDecimal.ZERO;
        BigDecimal totalFat = BigDecimal.ZERO;
        BigDecimal totalCarbs = BigDecimal.ZERO;
        BigDecimal totalSodium = BigDecimal.ZERO;

        List<MealRecordDTO> meals = new ArrayList<>();
        for (DailyDietRecord r : records) {
            totalCal = totalCal.add(r.getActualCalories() != null ? r.getActualCalories() : BigDecimal.ZERO);
            totalProtein = totalProtein.add(r.getActualProtein() != null ? r.getActualProtein() : BigDecimal.ZERO);
            totalFat = totalFat.add(r.getActualFat() != null ? r.getActualFat() : BigDecimal.ZERO);
            totalCarbs = totalCarbs.add(r.getActualCarbs() != null ? r.getActualCarbs() : BigDecimal.ZERO);
            totalSodium = totalSodium.add(r.getActualSodium() != null ? r.getActualSodium() : BigDecimal.ZERO);

            MealTemplate template = r.getTemplateId() != null
                    ? mealTemplateMapper.selectById(r.getTemplateId()) : null;

            MealRecordDTO mr = new MealRecordDTO();
            mr.setMealType(r.getMealType());
            mr.setTemplateName(template != null ? template.getName() : "未知");
            mr.setCalories(r.getActualCalories());
            mr.setProtein(r.getActualProtein());
            mr.setSodium(r.getActualSodium());
            meals.add(mr);
        }

        dto.setActualCalories(totalCal.setScale(1, RoundingMode.HALF_UP));
        dto.setActualProtein(totalProtein.setScale(1, RoundingMode.HALF_UP));
        dto.setActualFat(totalFat.setScale(1, RoundingMode.HALF_UP));
        dto.setActualCarbs(totalCarbs.setScale(1, RoundingMode.HALF_UP));
        dto.setActualSodium(totalSodium.setScale(0, RoundingMode.HALF_UP));
        dto.setMeals(meals);

        // 完成率
        if (dto.getTargetCalories() != null && dto.getTargetCalories() > 0) {
            dto.setCalorieRate(totalCal.divide(BigDecimal.valueOf(dto.getTargetCalories()), 3, RoundingMode.HALF_UP)
                    .multiply(HUNDRED).setScale(1, RoundingMode.HALF_UP));
        } else {
            dto.setCalorieRate(BigDecimal.ZERO);
        }

        if (dto.getTargetProtein() != null && dto.getTargetProtein().compareTo(BigDecimal.ZERO) > 0) {
            dto.setProteinRate(totalProtein.divide(dto.getTargetProtein(), 3, RoundingMode.HALF_UP)
                    .multiply(HUNDRED).setScale(1, RoundingMode.HALF_UP));
        } else {
            dto.setProteinRate(BigDecimal.ZERO);
        }

        if (dto.getMaxSodium() != null && dto.getMaxSodium() > 0) {
            dto.setSodiumRate(totalSodium.divide(BigDecimal.valueOf(dto.getMaxSodium()), 3, RoundingMode.HALF_UP)
                    .multiply(HUNDRED).setScale(1, RoundingMode.HALF_UP));
        } else {
            dto.setSodiumRate(BigDecimal.ZERO);
        }

        // 热量缺口
        dto.setCalorieGap(BigDecimal.valueOf(dto.getTargetCalories()).subtract(totalCal)
                .setScale(0, RoundingMode.HALF_UP));

        // 加载预警
        List<AlertLog> alertLogs = alertLogMapper.selectUnreadByDate(date);
        List<AlertDTO> alerts = new ArrayList<>();
        for (AlertLog al : alertLogs) {
            AlertDTO ad = new AlertDTO();
            ad.setType(al.getAlertType());
            ad.setLevel(al.getAlertLevel());
            ad.setMessage(al.getAlertMessage());
            alerts.add(ad);
        }
        dto.setAlerts(alerts);

        return dto;
    }

    /**
     * 检查预警
     */
    private void checkAlerts(LocalDate date) {
        // 查询当日营养汇总
        List<DailyDietRecord> records = dietRecordMapper.selectList(
                new LambdaQueryWrapper<DailyDietRecord>()
                        .eq(DailyDietRecord::getRecordDate, date)
        );

        BigDecimal totalSodium = records.stream()
                .map(r -> r.getActualSodium() != null ? r.getActualSodium() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<>());

        // 钠超标检测
        int maxSodium = profile != null ? profile.getMaxSodiumMg() : 2000;
        if (totalSodium.compareTo(BigDecimal.valueOf(maxSodium)) > 0) {
            AlertLog alert = new AlertLog();
            alert.setAlertDate(date);
            alert.setAlertType("SODIUM_EXCEED");
            alert.setAlertLevel("WARN");
            alert.setAlertMessage(String.format("今日钠摄入已达%smg，超过上限%smg，建议减少腌渍配菜、多喝水补钾",
                    totalSodium.intValue(), maxSodium));
            alert.setCurrentValue(totalSodium);
            alert.setThresholdValue(BigDecimal.valueOf(maxSodium));
            alert.setIsRead(0);
            alertLogMapper.insert(alert);
        }

        // 蛋白不足检测
        BigDecimal totalProtein = records.stream()
                .map(r -> r.getActualProtein() != null ? r.getActualProtein() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (profile != null && profile.getTargetProteinG() != null) {
            BigDecimal minProtein = profile.getTargetProteinG().multiply(new BigDecimal("0.8"));
            if (totalProtein.compareTo(minProtein) < 0) {
                AlertLog alert = new AlertLog();
                alert.setAlertDate(date);
                alert.setAlertType("PROTEIN_LOW");
                alert.setAlertLevel("WARN");
                alert.setAlertMessage(String.format("今日蛋白质摄入仅%sg，低于目标80%%(%sg)，注意补充蛋白",
                        totalProtein.setScale(1, RoundingMode.HALF_UP), minProtein.setScale(1, RoundingMode.HALF_UP)));
                alert.setCurrentValue(totalProtein);
                alert.setThresholdValue(minProtein);
                alert.setIsRead(0);
                alertLogMapper.insert(alert);
            }
        }
    }
}
