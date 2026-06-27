package com.dietplan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dietplan.entity.Ingredient;
import com.dietplan.mapper.IngredientMapper;
import com.dietplan.service.IngredientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IngredientServiceImpl implements IngredientService {

    private final IngredientMapper ingredientMapper;

    @Override
    public List<Ingredient> listAvailable() {
        return ingredientMapper.selectList(
                new LambdaQueryWrapper<Ingredient>()
                        .eq(Ingredient::getIsForbidden, 0)
                        .orderByAsc(Ingredient::getCategory)
        );
    }

    @Override
    public List<Ingredient> listByCategory(String category) {
        return ingredientMapper.selectList(
                new LambdaQueryWrapper<Ingredient>()
                        .eq(Ingredient::getIsForbidden, 0)
                        .eq(Ingredient::getCategory, category)
        );
    }

    @Override
    public List<Ingredient> listForbidden() {
        return ingredientMapper.selectList(
                new LambdaQueryWrapper<Ingredient>()
                        .eq(Ingredient::getIsForbidden, 1)
        );
    }
}
