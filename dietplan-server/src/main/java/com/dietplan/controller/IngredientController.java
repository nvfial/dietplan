package com.dietplan.controller;

import com.dietplan.dto.R;
import com.dietplan.entity.Ingredient;
import com.dietplan.service.IngredientService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 食材库控制器
 */
@RestController
@RequestMapping("/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    /** 查询所有可用食材 */
    @GetMapping
    public R<List<Ingredient>> listAvailable() {
        return R.ok(ingredientService.listAvailable());
    }

    /** 按分类查询 */
    @GetMapping("/category/{category}")
    public R<List<Ingredient>> listByCategory(@PathVariable String category) {
        return R.ok(ingredientService.listByCategory(category));
    }

    /** 查询禁用食材 */
    @GetMapping("/forbidden")
    public R<List<Ingredient>> listForbidden() {
        return R.ok(ingredientService.listForbidden());
    }
}
