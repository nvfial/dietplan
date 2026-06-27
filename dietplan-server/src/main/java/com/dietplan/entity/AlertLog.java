package com.dietplan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 饮食预警记录表
 */
@Data
@TableName("alert_logs")
public class AlertLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 预警日期 */
    private LocalDate alertDate;

    /** 预警类型：SODIUM_EXCEED/PROTEIN_LOW/CALORIE_GAP */
    private String alertType;

    /** 预警级别：WARN/CRITICAL */
    private String alertLevel;

    /** 预警消息 */
    private String alertMessage;

    /** 当前值 */
    private BigDecimal currentValue;

    /** 阈值 */
    private BigDecimal thresholdValue;

    /** 是否已读 */
    private Integer isRead;

    private LocalDateTime createdAt;
}
