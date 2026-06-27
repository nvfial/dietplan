package com.dietplan.dto;

import lombok.Data;

/**
 * 预警DTO
 */
@Data
public class AlertDTO {

    private String type;
    private String level;
    private String message;
}
