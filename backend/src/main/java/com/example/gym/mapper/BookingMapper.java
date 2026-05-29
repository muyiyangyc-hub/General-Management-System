package com.example.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.gym.entity.Booking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface BookingMapper extends BaseMapper<Booking> {

    // --- 兼容 Controller 的自定义方法 ---

    // 1. 获取所有预约 (Controller 中调用了 findAll)
    @Select("SELECT * FROM gym_booking")
    List<Booking> findAll();

    // 2. 根据用户ID获取预约 (Controller 中调用了 findByUserId)
    @Select("SELECT * FROM gym_booking WHERE user_id = #{userId}")
    List<Booking> findByUserId(Long userId);

    // 3. 更新状态 (Controller 中调用了 updateStatus)
    @Update("UPDATE gym_booking SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    // 4. 检查冲突 (预留功能，防止同一场地同一时间重复预约)
    @Select("SELECT * FROM gym_booking WHERE venue_id = #{venueId} AND booking_date = #{date} AND status != 2 AND status != 3")
    List<Booking> findActiveBookingsByVenueAndDate(@Param("venueId") Long venueId, @Param("date") String date);

    // --- 修改：统计功能 (数据看板核心) ---
    // 统计本周每个场地的预约数量 (YEARWEEK(..., 1) 表示以周一为一周开始)
    // LEFT JOIN 的条件中加入日期限制，确保即使场地本周无预约也能显示出来（次数为0）
    @Select("SELECT v.name as name, COUNT(b.id) as value " +
            "FROM gym_venue v " +
            "LEFT JOIN gym_booking b ON v.id = b.venue_id " +
            "AND YEARWEEK(b.booking_date, 1) = YEARWEEK(CURDATE(), 1) " +
            "GROUP BY v.id, v.name " +
            "ORDER BY value DESC")
    List<Map<String, Object>> countBookingsByVenue();
}