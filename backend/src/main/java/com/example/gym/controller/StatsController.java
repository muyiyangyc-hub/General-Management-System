package com.example.gym.controller;
//数据看板
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.gym.common.Result;
import com.example.gym.entity.User;
import com.example.gym.entity.CourseOrder;
import com.example.gym.entity.Booking;
import com.example.gym.entity.Venue;
import com.example.gym.mapper.UserMapper;
import com.example.gym.mapper.CourseOrderMapper;
import com.example.gym.mapper.BookingMapper;
import com.example.gym.mapper.VenueMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@CrossOrigin
public class StatsController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CourseOrderMapper courseOrderMapper;

    @Autowired
    private BookingMapper bookingMapper;

    @Autowired
    private VenueMapper venueMapper;

    /**
     * 获取全局概览统计数据：总营业额、新增用户等
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> data = new HashMap<>();

        try {
            // 1. 统计本月新增用户
            QueryWrapper<User> userQuery = new QueryWrapper<>();
            String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
            userQuery.apply("DATE_FORMAT(create_time, '%Y-%m') = '" + currentMonth + "'");
            Long newUsers = userMapper.selectCount(userQuery);
            data.put("newUsers", newUsers != null ? newUsers : 0);

            // 2. 统计课程销售额
            QueryWrapper<CourseOrder> orderQuery = new QueryWrapper<>();
            // 如果订单有支付状态字段，请解开下方的注释（例如 1 为已支付）
            // orderQuery.eq("status", 1);
            List<CourseOrder> orders = courseOrderMapper.selectList(orderQuery);
            BigDecimal courseSales = BigDecimal.ZERO;
            for (CourseOrder order : orders) {
                if (order.getPrice() != null) {
                    courseSales = courseSales.add(order.getPrice());
                }
            }

            // 3. 统计场地预约收入
            QueryWrapper<Booking> bookingQuery = new QueryWrapper<>();
            bookingQuery.eq("status", 1); // 状态为 1 (预约成功) 才算收入
            List<Booking> bookings = bookingMapper.selectList(bookingQuery);
            BigDecimal venueSales = BigDecimal.ZERO;

            for (Booking b : bookings) {
                // 根据场地价格和预约时长实时计算该笔预约的金额
                if (b.getVenueId() != null && b.getStartTime() != null && b.getEndTime() != null) {
                    Venue venue = venueMapper.selectById(b.getVenueId());
                    if (venue != null && venue.getPrice() != null) {
                        long hours = Duration.between(b.getStartTime(), b.getEndTime()).toHours();
                        if (hours < 1) hours = 1; // 不满1小时按1小时算
                        BigDecimal cost = venue.getPrice().multiply(new BigDecimal(hours));
                        venueSales = venueSales.add(cost);
                    }
                }
            }

            // 4. 计算总营业额 (课程 + 场地)
            BigDecimal totalRevenue = courseSales.add(venueSales);
            data.put("totalRevenue", totalRevenue);

            return Result.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("500", "获取统计数据失败: " + e.getMessage());
        }
    }
}