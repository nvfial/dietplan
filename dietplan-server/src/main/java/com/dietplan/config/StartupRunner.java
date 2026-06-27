package com.dietplan.config;

import com.dietplan.service.MealTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 启动时自动计算所有模板营养值
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StartupRunner implements CommandLineRunner {

    private final MealTemplateService mealTemplateService;

    @Override
    public void run(String... args) {
        log.info("正在初始化模板营养数据...");
        mealTemplateService.recalcAllTemplates();
        log.info("模板营养数据初始化完成");
    }
}
