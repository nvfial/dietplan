package com.dietplan.service;

import com.dietplan.dto.MealTemplateDTO;

import java.util.List;

/**
 * 配餐模板服务
 */
public interface MealTemplateService {

    /** 查询所有午餐模板（含食材明细） */
    List<MealTemplateDTO> listLunchTemplates();

    /** 根据ID查模板详情（含食材明细） */
    MealTemplateDTO getById(Long id);

    /** 查晚餐固定模板 */
    MealTemplateDTO getDinnerTemplate();

    /** 根据主食分类查午餐模板 */
    List<MealTemplateDTO> listByStaple(String stapleCategory);

    /** 重新计算所有模板营养值 */
    void recalcAllTemplates();
}
