package com.dietplan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dietplan.entity.AlertLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface AlertLogMapper extends BaseMapper<AlertLog> {

    /** 查询某日未读预警 */
    @Select("SELECT * FROM alert_logs WHERE alert_date = #{date} AND is_read = 0 ORDER BY alert_level DESC")
    List<AlertLog> selectUnreadByDate(LocalDate date);

    /** 查询最近N条预警 */
    @Select("SELECT * FROM alert_logs ORDER BY created_at DESC LIMIT #{limit}")
    List<AlertLog> selectRecent(int limit);
}
