package com.dietplan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dietplan.entity.DailyDietRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface DailyDietRecordMapper extends BaseMapper<DailyDietRecord> {

    /** 查询某天所有餐次记录 */
    @Select("SELECT * FROM daily_diet_records WHERE record_date = #{date}")
    List<DailyDietRecord> selectByDate(LocalDate date);

    /** 查询某周记录 */
    @Select("SELECT * FROM daily_diet_records WHERE record_date BETWEEN #{start} AND #{end} ORDER BY record_date")
    List<DailyDietRecord> selectByDateRange(@Param("start") LocalDate start, @Param("end") LocalDate end);

    /** 某日营养汇总 */
    @Select("SELECT " +
            "COALESCE(SUM(actual_calories), 0) as total_cal, " +
            "COALESCE(SUM(actual_protein), 0) as total_protein, " +
            "COALESCE(SUM(actual_sodium), 0) as total_sodium " +
            "FROM daily_diet_records WHERE record_date = #{date}")
    DailyNutrientSummary sumByDate(LocalDate date);

    /** 该接口仅用于接收SQL返回，实际用Map接收更为合适 */
    class DailyNutrientSummary {
        public double totalCal;
        public double totalProtein;
        public double totalSodium;
    }
}
