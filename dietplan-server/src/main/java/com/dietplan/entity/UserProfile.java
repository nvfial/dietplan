package com.dietplan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户身体参数表
 */
@Data
@TableName("user_profile")
public class UserProfile {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 昵称 */
    private String nickname;

    /** 身高(cm) */
    private BigDecimal heightCm;

    /** 体重(kg) */
    private BigDecimal weightKg;

    /** 年龄 */
    private Integer age;

    /** 性别：MALE/FEMALE */
    private String gender;

    /** 运动频率 */
    private String activityLevel;

    /** 每日总消耗(TDEE) */
    private Integer dailyTdee;

    /** 每日目标热量(kcal) */
    private Integer targetCalories;

    /** 每日目标蛋白质(g) */
    private BigDecimal targetProteinG;

    /** 每日最大钠摄入(mg) */
    private Integer maxSodiumMg;

    /** 每日热量缺口(kcal) */
    private Integer targetCalDeficit;

    /** 晚餐锁定极简模式 */
    private Integer dinnerModeLocked;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
