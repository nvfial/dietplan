package com.dietplan.service;

import com.dietplan.entity.Ingredient;

import java.util.List;

/**
 * 食材服务
 */
public interface IngredientService {

    /** 查询所有可用食材 */
    List<Ingredient> listAvailable();

    /** 按分类查询 */
    List<Ingredient> listByCategory(String category);

    /** 查询禁用食材 */
    List<Ingredient> listForbidden();
}
