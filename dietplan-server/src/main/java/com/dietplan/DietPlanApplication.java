package com.dietplan;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.dietplan.mapper")
public class DietPlanApplication {

    public static void main(String[] args) {
        SpringApplication.run(DietPlanApplication.class, args);
    }
}
