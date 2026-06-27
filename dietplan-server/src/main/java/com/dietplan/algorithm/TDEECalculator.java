package com.dietplan.algorithm;

import com.dietplan.entity.UserProfile;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * TDEE计算器
 * 使用Mifflin-St Jeor公式
 */
public class TDEECalculator {

    /**
     * 计算基础代谢率BMR
     * 男性: 10 × 体重(kg) + 6.25 × 身高(cm) - 5 × 年龄 + 5
     * 女性: 10 × 体重(kg) + 6.25 × 身高(cm) - 5 × 年龄 - 161
     */
    public static double calcBMR(double weightKg, double heightCm, int age, String gender) {
        double bmr = 10 * weightKg + 6.25 * heightCm - 5 * age;
        if ("MALE".equalsIgnoreCase(gender)) {
            bmr += 5;
        } else {
            bmr -= 161;
        }
        return bmr;
    }

    /**
     * 根据运动量计算TDEE
     */
    public static double calcTDEE(double bmr, String activityLevel) {
        return switch (activityLevel != null ? activityLevel.toUpperCase() : "LIGHT") {
            case "SEDENTARY" -> bmr * 1.2;
            case "LIGHT" -> bmr * 1.375;
            case "MODERATE" -> bmr * 1.55;
            case "ACTIVE" -> bmr * 1.725;
            default -> bmr * 1.375;
        };
    }

    /**
     * 根据用户档案直接计算TDEE
     */
    public static int calcFromProfile(UserProfile profile) {
        double bmr = calcBMR(
                profile.getWeightKg().doubleValue(),
                profile.getHeightCm().doubleValue(),
                profile.getAge(),
                profile.getGender()
        );
        return (int) Math.round(calcTDEE(bmr, profile.getActivityLevel()));
    }

    /**
     * 计算推荐蛋白摄入：体重 × 系数
     * 减脂期：1.6 - 2.0 g/kg
     * 默认使用1.7
     */
    public static BigDecimal calcTargetProtein(UserProfile profile) {
        return profile.getWeightKg().multiply(new BigDecimal("1.7")).setScale(1, RoundingMode.HALF_UP);
    }

    /**
     * 计算推荐钠上限
     */
    public static int calcMaxSodium() {
        return 2000; // mg，减脂固定上限
    }
}
