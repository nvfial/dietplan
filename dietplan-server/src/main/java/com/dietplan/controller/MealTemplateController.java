package com.dietplan.controller;

import com.dietplan.dto.MealTemplateDTO;
import com.dietplan.dto.R;
import com.dietplan.service.MealTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 配餐模板控制器
 */
@RestController
@RequestMapping("/templates")
@RequiredArgsConstructor
public class MealTemplateController {

    private final MealTemplateService mealTemplateService;

    /** 查询所有午餐模板（含食材明细） */
    @GetMapping("/lunch")
    public R<List<MealTemplateDTO>> listLunchTemplates() {
        return R.ok(mealTemplateService.listLunchTemplates());
    }

    /** 查询晚餐固定模板 */
    @GetMapping("/dinner")
    public R<MealTemplateDTO> getDinnerTemplate() {
        return R.ok(mealTemplateService.getDinnerTemplate());
    }

    /** 根据ID查模板详情 */
    @GetMapping("/{id}")
    public R<MealTemplateDTO> getById(@PathVariable Long id) {
        return R.ok(mealTemplateService.getById(id));
    }

    /** 按主食分类查模板 */
    @GetMapping("/staple/{stapleCategory}")
    public R<List<MealTemplateDTO>> listByStaple(@PathVariable String stapleCategory) {
        return R.ok(mealTemplateService.listByStaple(stapleCategory));
    }

    /** 重新计算所有模板营养值 */
    @PostMapping("/recalc")
    public R<Void> recalcAll() {
        mealTemplateService.recalcAllTemplates();
        return R.ok();
    }
}
