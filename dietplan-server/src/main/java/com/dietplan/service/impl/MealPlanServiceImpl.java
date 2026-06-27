package com.dietplan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dietplan.algorithm.StapleRotationEngine;
import com.dietplan.dto.*;
import com.dietplan.entity.*;
import com.dietplan.mapper.*;
import com.dietplan.service.MealPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MealPlanServiceImpl implements MealPlanService {

    private final WeeklyPlanMapper weeklyPlanMapper;
    private final MealTemplateMapper mealTemplateMapper;
    private final MealTemplateItemMapper mealTemplateItemMapper;
    private final IngredientMapper ingredientMapper;
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Override
    @Transactional
    public WeeklyPlanDTO generateWeeklyPlan(LocalDate weekStart) {
        // 确保weekStart是周一
        weekStart = weekStart.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        // 检查是否已存在
        List<WeeklyPlan> existing = weeklyPlanMapper.selectByWeek(weekStart);
        if (!existing.isEmpty()) {
            return buildDTO(weekStart, existing);
        }

        // 1. 生成主食轮换模式
        StapleRotationEngine engine = new StapleRotationEngine();
        String[] staplePattern = engine.generateStaplePattern();

        // 2. 获取所有午餐模板，按主食分类
        Map<String, List<MealTemplate>> lunchByStaple = new HashMap<>();
        lunchByStaple.put("RICE", mealTemplateMapper.selectActiveLunches().stream()
                .filter(t -> "RICE".equals(t.getStapleCategory())).collect(Collectors.toList()));
        lunchByStaple.put("BREAD", mealTemplateMapper.selectActiveLunches().stream()
                .filter(t -> "BREAD".equals(t.getStapleCategory())).collect(Collectors.toList()));
        lunchByStaple.put("CHICKPEA", mealTemplateMapper.selectActiveLunches().stream()
                .filter(t -> "CHICKPEA".equals(t.getStapleCategory())).collect(Collectors.toList()));

        // 3. 获取晚餐固定模板
        MealTemplate dinnerTemplate = mealTemplateMapper.selectOne(
                new LambdaQueryWrapper<MealTemplate>()
                        .eq(MealTemplate::getMealType, "DINNER")
                        .eq(MealTemplate::getIsActive, 1)
                        .last("LIMIT 1")
        );

        // 4. 去重：记录已使用模板，确保不重复
        Set<Long> usedTemplateIds = new HashSet<>();
        Random random = new Random();
        List<WeeklyPlan> plans = new ArrayList<>();

        for (int dayIdx = 0; dayIdx < 7; dayIdx++) {
            int dayOfWeek = dayIdx + 1;
            String staple = staplePattern[dayIdx];
            List<MealTemplate> candidates = lunchByStaple.get(staple);

            if (candidates == null || candidates.isEmpty()) continue;

            // 从未使用过的候选中选择，如果全部用过则重置
            List<MealTemplate> available = candidates.stream()
                    .filter(t -> !usedTemplateIds.contains(t.getId()))
                    .collect(Collectors.toList());

            if (available.isEmpty()) {
                usedTemplateIds.clear();
                available = new ArrayList<>(candidates);
            }

            MealTemplate chosen = available.get(random.nextInt(available.size()));
            usedTemplateIds.add(chosen.getId());

            // 创建午餐计划
            WeeklyPlan lunchPlan = new WeeklyPlan();
            lunchPlan.setWeekStartDate(weekStart);
            lunchPlan.setDayOfWeek(dayOfWeek);
            lunchPlan.setMealType("LUNCH");
            lunchPlan.setTemplateId(chosen.getId());
            lunchPlan.setIsLocked(0);
            lunchPlan.setIsConsumed(0);
            plans.add(lunchPlan);

            // 创建晚餐计划（固定）
            if (dinnerTemplate != null) {
                WeeklyPlan dinnerPlan = new WeeklyPlan();
                dinnerPlan.setWeekStartDate(weekStart);
                dinnerPlan.setDayOfWeek(dayOfWeek);
                dinnerPlan.setMealType("DINNER");
                dinnerPlan.setTemplateId(dinnerTemplate.getId());
                dinnerPlan.setIsLocked(1);
                dinnerPlan.setIsConsumed(0);
                plans.add(dinnerPlan);
            }
        }

        // 批量插入
        for (WeeklyPlan plan : plans) {
            weeklyPlanMapper.insert(plan);
        }

        return buildDTO(weekStart, plans);
    }

    @Override
    public WeeklyPlanDTO getWeeklyPlan(LocalDate weekStart) {
        weekStart = weekStart.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<WeeklyPlan> plans = weeklyPlanMapper.selectByWeek(weekStart);
        return buildDTO(weekStart, plans);
    }

    @Override
    public void replaceMeal(Long planId, Long newTemplateId) {
        WeeklyPlan plan = weeklyPlanMapper.selectById(planId);
        if (plan != null) {
            plan.setTemplateId(newTemplateId);
            plan.setIsLocked(1); // 手动替换后锁定
            weeklyPlanMapper.updateById(plan);
        }
    }

    @Override
    public void toggleLock(Long planId, boolean locked) {
        WeeklyPlan plan = weeklyPlanMapper.selectById(planId);
        if (plan != null) {
            plan.setIsLocked(locked ? 1 : 0);
            weeklyPlanMapper.updateById(plan);
        }
    }

    /**
     * 构建一周计划DTO
     */
    private WeeklyPlanDTO buildDTO(LocalDate weekStart, List<WeeklyPlan> plans) {
        WeeklyPlanDTO dto = new WeeklyPlanDTO();
        dto.setWeekStartDate(weekStart);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");

        // 按天分组
        Map<Integer, List<WeeklyPlan>> byDay = plans.stream()
                .collect(Collectors.groupingBy(WeeklyPlan::getDayOfWeek));

        List<DayPlanDTO> days = new ArrayList<>();
        for (int d = 0; d < 7; d++) {
            int dayOfWeek = d + 1;
            LocalDate date = weekStart.plusDays(d);
            List<WeeklyPlan> dayPlans = byDay.getOrDefault(dayOfWeek, Collections.emptyList());

            DayPlanDTO dayDTO = new DayPlanDTO();
            dayDTO.setDayOfWeek(dayOfWeek);
            dayDTO.setDateStr(date.format(fmt));

            for (WeeklyPlan plan : dayPlans) {
                MealPlanItem item = buildMealPlanItem(plan);
                if ("LUNCH".equals(plan.getMealType())) {
                    dayDTO.setLunch(item);
                } else if ("DINNER".equals(plan.getMealType())) {
                    dayDTO.setDinner(item);
                }
            }
            days.add(dayDTO);
        }
        dto.setDays(days);
        return dto;
    }

    /**
     * 构建单个配餐计划项
     */
    private MealPlanItem buildMealPlanItem(WeeklyPlan plan) {
        MealTemplate template = mealTemplateMapper.selectById(plan.getTemplateId());
        if (template == null) return null;

        MealPlanItem item = new MealPlanItem();
        item.setPlanId(plan.getId());
        item.setTemplateId(template.getId());
        item.setTemplateName(template.getName());
        item.setStapleCategory(template.getStapleCategory());
        item.setTotalCalories(template.getTotalCalories());
        item.setTotalProtein(template.getTotalProtein());
        item.setTotalSodium(template.getTotalSodium());
        item.setPrepInstructions(template.getPrepInstructions());
        item.setStorageMethod(template.getStorageMethod());
        item.setHeatingRule(template.getHeatingRule());
        item.setPackMethod(template.getPackMethod());
        item.setLocked(plan.getIsLocked() == 1);
        item.setConsumed(plan.getIsConsumed() == 1);

        // 食材明细
        List<MealTemplateItem> items = mealTemplateItemMapper.selectList(
                new LambdaQueryWrapper<MealTemplateItem>()
                        .eq(MealTemplateItem::getTemplateId, template.getId())
                        .orderByAsc(MealTemplateItem::getSortOrder)
        );

        List<Ingredient> allIngredients = ingredientMapper.selectList(null);
        Map<Long, Ingredient> ingMap = allIngredients.stream()
                .collect(Collectors.toMap(Ingredient::getId, i -> i));

        List<TemplateItemDTO> itemDTOs = new ArrayList<>();
        for (MealTemplateItem mti : items) {
            Ingredient ing = ingMap.get(mti.getIngredientId());
            if (ing == null) continue;

            TemplateItemDTO tid = new TemplateItemDTO();
            tid.setIngredientId(ing.getId());
            tid.setIngredientName(ing.getName());
            tid.setCategory(ing.getCategory());
            tid.setPortionGrams(mti.getPortionGrams());
            tid.setProcessingNote(ing.getProcessingNote());

            BigDecimal factor = BigDecimal.valueOf(mti.getPortionGrams())
                    .divide(HUNDRED, 4, RoundingMode.HALF_UP);
            tid.setCalories(ing.getCalories().multiply(factor).setScale(1, RoundingMode.HALF_UP));
            tid.setProtein(ing.getProtein().multiply(factor).setScale(1, RoundingMode.HALF_UP));
            tid.setFat(ing.getFat().multiply(factor).setScale(1, RoundingMode.HALF_UP));
            tid.setCarbs(ing.getCarbs().multiply(factor).setScale(1, RoundingMode.HALF_UP));
            tid.setSodiumCorrected(ing.getSodiumCorrected().multiply(factor).setScale(0, RoundingMode.HALF_UP));

            itemDTOs.add(tid);
        }
        item.setItems(itemDTOs);
        return item;
    }
}
