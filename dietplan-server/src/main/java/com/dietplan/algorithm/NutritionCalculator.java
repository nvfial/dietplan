package com.dietplan.algorithm;

import com.dietplan.entity.Ingredient;
import com.dietplan.entity.MealTemplateItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 营养计算器
 * 根据食材列表和分量计算总热量/蛋白/脂肪/碳水/钠
 */
public class NutritionCalculator {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    /**
     * 根据模板食材列表计算营养总和
     */
    public static NutritionResult calculate(List<MealTemplateItem> items, List<Ingredient> ingredients) {
        BigDecimal totalCal = BigDecimal.ZERO;
        BigDecimal totalProtein = BigDecimal.ZERO;
        BigDecimal totalFat = BigDecimal.ZERO;
        BigDecimal totalCarbs = BigDecimal.ZERO;
        BigDecimal totalSodium = BigDecimal.ZERO;

        for (MealTemplateItem item : items) {
            Ingredient ing = ingredients.stream()
                    .filter(i -> i.getId().equals(item.getIngredientId()))
                    .findFirst().orElse(null);
            if (ing == null) continue;

            BigDecimal factor = BigDecimal.valueOf(item.getPortionGrams()).divide(HUNDRED, 4, RoundingMode.HALF_UP);

            totalCal = totalCal.add(ing.getCalories().multiply(factor));
            totalProtein = totalProtein.add(ing.getProtein().multiply(factor));
            totalFat = totalFat.add(ing.getFat().multiply(factor));
            totalCarbs = totalCarbs.add(ing.getCarbs().multiply(factor));
            totalSodium = totalSodium.add(ing.getSodiumCorrected().multiply(factor));
        }

        return new NutritionResult(
                totalCal.setScale(1, RoundingMode.HALF_UP),
                totalProtein.setScale(1, RoundingMode.HALF_UP),
                totalFat.setScale(1, RoundingMode.HALF_UP),
                totalCarbs.setScale(1, RoundingMode.HALF_UP),
                totalSodium.setScale(0, RoundingMode.HALF_UP)
        );
    }

    /**
     * 营养计算结果
     */
    public record NutritionResult(
            BigDecimal calories,
            BigDecimal protein,
            BigDecimal fat,
            BigDecimal carbs,
            BigDecimal sodium
    ) {}
}
