package com.dietplan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dietplan.entity.WeeklyPlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface WeeklyPlanMapper extends BaseMapper<WeeklyPlan> {

    /** 查询某周计划 */
    @Select("SELECT * FROM weekly_plans WHERE week_start_date = #{weekStart} ORDER BY day_of_week, meal_type")
    List<WeeklyPlan> selectByWeek(LocalDate weekStart);

    /** 查询某天计划 */
    @Select("SELECT wp.*, mt.name as template_name, mt.staple_category " +
            "FROM weekly_plans wp " +
            "JOIN meal_templates mt ON wp.template_id = mt.id " +
            "WHERE wp.week_start_date = #{weekStart} AND wp.day_of_week = #{dayOfWeek}")
    List<WeeklyPlan> selectByWeekAndDay(@Param("weekStart") LocalDate weekStart, @Param("dayOfWeek") int dayOfWeek);
}
