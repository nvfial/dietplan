package com.dietplan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日饮食记录表
 */
@Data
@TableName("daily_diet_records")
public class DailyDietRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 记录日期 */
    private LocalDate recordDate;

    /** 餐次 */
    private String mealType;

    /** 使用的模板ID */
    private Long templateId;

    /** 实际摄入热量 */
    private BigDecimal actualCalories;

    /** 实际摄入蛋白质(g) */
    private BigDecimal actualProtein;

    /** 实际摄入脂肪(g) */
    private BigDecimal actualFat;

    /** 实际摄入碳水(g) */
    private BigDecimal actualCarbs;

    /** 实际摄入钠(mg) */
    private BigDecimal actualSodium;

    /** 是否钠超标 */
    private Integer isSodiumExceeded;

    /** 是否蛋白不足 */
    private Integer isProteinLow;

    /** 备注 */
    private String notes;

    private LocalDateTime createdAt;
}
