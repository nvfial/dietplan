package com.dietplan.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 每周计划视图DTO
 */
@Data
public class WeeklyPlanDTO {

    private LocalDate weekStartDate;
    private List<DayPlanDTO> days;
}
