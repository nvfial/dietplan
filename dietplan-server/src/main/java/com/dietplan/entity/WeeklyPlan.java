package com.dietplan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每周轮换计划表
 */
@Data
@TableName("weekly_plans")
public class WeeklyPlan {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 周起始日期(周一) */
    private LocalDate weekStartDate;

    /** 星期几：1-周一 ~ 7-周日 */
    private Integer dayOfWeek;

    /** 餐次 */
    private String mealType;

    /** 模板ID */
    private Long templateId;

    /** 是否锁定(手动替换后) */
    private Integer isLocked;

    /** 是否已食用 */
    private Integer isConsumed;

    private LocalDateTime createdAt;
}
