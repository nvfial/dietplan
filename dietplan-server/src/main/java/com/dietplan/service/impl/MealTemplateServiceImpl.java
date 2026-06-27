package com.dietplan.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dietplan.algorithm.NutritionCalculator;
import com.dietplan.algorithm.NutritionCalculator.NutritionResult;
import com.dietplan.dto.MealTemplateDTO;
import com.dietplan.dto.TemplateItemDTO;
import com.dietplan.entity.Ingredient;
import com.dietplan.entity.MealTemplate;
import com.dietplan.entity.MealTemplateItem;
import com.dietplan.mapper.IngredientMapper;
import com.dietplan.mapper.MealTemplateItemMapper;
import com.dietplan.mapper.MealTemplateMapper;
import com.dietplan.service.MealTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MealTemplateServiceImpl implements MealTemplateService {

    private final MealTemplateMapper mealTemplateMapper;
    private final MealTemplateItemMapper mealTemplateItemMapper;
    private final IngredientMapper ingredientMapper;

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    @Override
    public List<MealTemplateDTO> listLunchTemplates() {
        List<MealTemplate> templates = mealTemplateMapper.selectList(
                new LambdaQueryWrapper<MealTemplate>()
                        .eq(MealTemplate::getMealType, "LUNCH")
                        .eq(MealTemplate::getIsActive, 1)
        );
        return templates.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public MealTemplateDTO getById(Long id) {
        MealTemplate template = mealTemplateMapper.selectById(id);
        if (template == null) return null;
        return toDTO(template);
    }

    @Override
    public MealTemplateDTO getDinnerTemplate() {
        MealTemplate template = mealTemplateMapper.selectOne(
                new LambdaQueryWrapper<MealTemplate>()
                        .eq(MealTemplate::getMealType, "DINNER")
                        .eq(MealTemplate::getIsActive, 1)
                        .last("LIMIT 1")
        );
        if (template == null) return null;
        return toDTO(template);
    }

    @Override
    public List<MealTemplateDTO> listByStaple(String stapleCategory) {
        List<MealTemplate> templates = mealTemplateMapper.selectList(
                new LambdaQueryWrapper<MealTemplate>()
                        .eq(MealTemplate::getMealType, "LUNCH")
                        .eq(MealTemplate::getStapleCategory, stapleCategory)
                        .eq(MealTemplate::getIsActive, 1)
        );
        return templates.stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public void recalcAllTemplates() {
        List<MealTemplate> templates = mealTemplateMapper.selectList(
                new LambdaQueryWrapper<MealTemplate>().eq(MealTemplate::getIsActive, 1)
        );
        for (MealTemplate template : templates) {
            List<MealTemplateItem> items = mealTemplateItemMapper.selectList(
                    new LambdaQueryWrapper<MealTemplateItem>()
                            .eq(MealTemplateItem::getTemplateId, template.getId())
            );
            if (items.isEmpty()) continue;

            List<Ingredient> allIngredients = ingredientMapper.selectList(null);
            NutritionResult result = NutritionCalculator.calculate(items, allIngredients);

            template.setTotalCalories(result.calories());
            template.setTotalProtein(result.protein());
            template.setTotalFat(result.fat());
            template.setTotalCarbs(result.carbs());
            template.setTotalSodium(result.sodium());
            mealTemplateMapper.updateById(template);
        }
    }

    /**
     * 将模板转为完整DTO（含食材明细）
     */
    private MealTemplateDTO toDTO(MealTemplate template) {
        MealTemplateDTO dto = BeanUtil.copyProperties(template, MealTemplateDTO.class);

        List<MealTemplateItem> items = mealTemplateItemMapper.selectList(
                new LambdaQueryWrapper<MealTemplateItem>()
                        .eq(MealTemplateItem::getTemplateId, template.getId())
                        .orderByAsc(MealTemplateItem::getSortOrder)
        );

        List<Ingredient> allIngredients = ingredientMapper.selectList(null);
        Map<Long, Ingredient> ingMap = allIngredients.stream()
                .collect(Collectors.toMap(Ingredient::getId, i -> i));

        List<TemplateItemDTO> itemDTOs = new ArrayList<>();
        for (MealTemplateItem item : items) {
            Ingredient ing = ingMap.get(item.getIngredientId());
            if (ing == null) continue;

            TemplateItemDTO itemDTO = new TemplateItemDTO();
            itemDTO.setIngredientId(ing.getId());
            itemDTO.setIngredientName(ing.getName());
            itemDTO.setCategory(ing.getCategory());
            itemDTO.setPortionGrams(item.getPortionGrams());
            itemDTO.setProcessingNote(ing.getProcessingNote());

            BigDecimal factor = BigDecimal.valueOf(item.getPortionGrams())
                    .divide(HUNDRED, 4, RoundingMode.HALF_UP);
            itemDTO.setCalories(ing.getCalories().multiply(factor).setScale(1, RoundingMode.HALF_UP));
            itemDTO.setProtein(ing.getProtein().multiply(factor).setScale(1, RoundingMode.HALF_UP));
            itemDTO.setFat(ing.getFat().multiply(factor).setScale(1, RoundingMode.HALF_UP));
            itemDTO.setCarbs(ing.getCarbs().multiply(factor).setScale(1, RoundingMode.HALF_UP));
            itemDTO.setSodiumCorrected(ing.getSodiumCorrected().multiply(factor).setScale(0, RoundingMode.HALF_UP));

            itemDTOs.add(itemDTO);
        }

        dto.setItems(itemDTOs);
        return dto;
    }
}
