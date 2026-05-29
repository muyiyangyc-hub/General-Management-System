package com.example.gym.controller;
//预约管理
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.gym.common.Result;
import com.example.gym.entity.Booking;
import com.example.gym.entity.User;
import com.example.gym.entity.Venue;
import com.example.gym.mapper.BookingMapper;
import com.example.gym.mapper.UserMapper;
import com.example.gym.mapper.VenueMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/booking")
@CrossOrigin
public class BookingController {

    @Autowired
    private BookingMapper bookingMapper;

    @Autowired
    private VenueMapper venueMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 1. 提交预约接口 (含扣费逻辑 + 时间冲突校验 + 维修状态拦截)
     */
    @PostMapping("/add")
    @Transactional // 开启事务
    public Result<?> addBooking(@RequestBody Booking booking) {
        try {
            // 1. 基础校验
            if (booking.getUserId() == null || booking.getVenueId() == null) {
                return Result.error("400", "参数不完整");
            }

            // ------------------ 【新增：场地维修状态拦截】 ------------------
            // 提前查询场地信息，检查是否处于报修/维护状态
            Venue venue = venueMapper.selectById(booking.getVenueId());
            if (venue == null) {
                return Result.error("404", "场地不存在");
            }
            // 假设状态 0 代表维护中/不可用
            if (venue.getStatus() != null && venue.getStatus() == 0) {
                return Result.error("400", "🚫 抱歉，该场地正在维修中，暂不可预约！");
            }
            // ---------------------------------------------------------------

            // ------------------ 【核心修复开始】 ------------------

            // 1.1 检查用户自身的时间冲突 (防止同一人在同一时间段预约多个场地)
            // 逻辑：查询该用户(userId)在当天(date)的有效订单中，是否有时间重叠
            QueryWrapper<Booking> userTimeCheck = new QueryWrapper<>();
            userTimeCheck.eq("user_id", booking.getUserId())
                    .eq("booking_date", booking.getBookingDate())
                    .ne("status", 2) // 排除已驳回
                    .ne("status", 3) // 排除已取消
                    // 时间重叠判断：(已存Start < 新End) AND (已存End > 新Start)
                    .lt("start_time", booking.getEndTime())
                    .gt("end_time", booking.getStartTime());

            if (bookingMapper.selectCount(userTimeCheck) > 0) {
                // 美化：更专业的提示文案
                return Result.error("400", "📅 预约冲突：检测到您在该时段已有行程，请调整时间");
            }

            // 1.2 检查场地是否被其他人抢先预约 (防止撞单)
            QueryWrapper<Booking> venueTimeCheck = new QueryWrapper<>();
            venueTimeCheck.eq("venue_id", booking.getVenueId())
                    .eq("booking_date", booking.getBookingDate())
                    .ne("status", 2) // 排除已驳回
                    .ne("status", 3) // 排除已取消
                    .lt("start_time", booking.getEndTime())
                    .gt("end_time", booking.getStartTime());

            if (bookingMapper.selectCount(venueTimeCheck) > 0) {
                // 美化：更清晰的状态说明
                return Result.error("400", "🚫 场地已满：该时段刚刚被抢订，请更换其他场次");
            }

            // ------------------ 【核心修复结束】 ------------------


            // 2. 计算费用
            // (注：venue 已经在上方提前查询，此处直接使用)
            // 计算时长 (小时)
            long hours = Duration.between(booking.getStartTime(), booking.getEndTime()).toHours();
            if (hours < 1) hours = 1; // 不足1小时按1小时算
            BigDecimal cost = venue.getPrice().multiply(new BigDecimal(hours));

            // 3. 扣费逻辑
            User user = userMapper.selectById(booking.getUserId());
            if (user.getBalance() == null) user.setBalance(BigDecimal.ZERO);

            if (user.getBalance().compareTo(cost) < 0) {
                return Result.error("400", "💰 余额不足：请充值后再进行预约");
            }

            // 扣除余额
            user.setBalance(user.getBalance().subtract(cost));
            userMapper.updateById(user);

            // 4. 保存预约
            booking.setStatus(1); // 默认直接预约成功
            booking.setCreateTime(LocalDateTime.now());
            int rows = bookingMapper.insert(booking);

            return rows > 0 ? Result.success("✅ 预约成功！系统已自动扣费 " + cost + " 元") : Result.error("500", "写入失败");
        } catch (Exception e) {
            e.printStackTrace(); // 方便调试
            return Result.error("500", "🚫 系统错误: " + e.getMessage());
        }
    }

    /**
     * 2. 查询指定日期的占用 (学生端)
     */
    @GetMapping("/listByDate")
    public Result<List<Booking>> getBookingsByDate(@RequestParam Long venueId, @RequestParam String date) {
        QueryWrapper<Booking> query = new QueryWrapper<>();
        // 排除 已驳回(2) 和 已取消(3)，包含 0, 1, 4(退款审核中) 都算占用
        query.eq("venue_id", venueId).eq("booking_date", date)
                .ne("status", 2)
                .ne("status", 3);
        return Result.success(bookingMapper.selectList(query));
    }

    /**
     * 3. 查询个人记录 (学生端)
     */
    @GetMapping("/my")
    public Result<List<Booking>> getMyBookings(@RequestParam Long userId) {
        QueryWrapper<Booking> query = new QueryWrapper<>();
        query.eq("user_id", userId).orderByDesc("create_time");
        return Result.success(bookingMapper.selectList(query));
    }

    /**
     * 4. 取消预约 (学生端)
     * 修改：如果是已成功(1)的订单，改为状态 4 (退款审核中)
     */
    @PostMapping("/cancel/{id}")
    public Result<?> cancelBooking(@PathVariable Long id) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) return Result.error("404", "记录不存在");

        // --- 检查时间是否已过 ---
        LocalDateTime bookingStartDateTime = LocalDateTime.of(booking.getBookingDate(), booking.getStartTime());

        // 如果当前时间已经晚于预约开始时间，则不允许取消
        if (LocalDateTime.now().isAfter(bookingStartDateTime)) {
            // 【修改点】：配合前端美化后的弹窗修改后端返回的提示文案
            return Result.error("400", "抱歉，您的预约时段已开始或已结束，系统无法自助取消。");
        }

        // Case A: 待审核(0) -> 直接取消
        if (booking.getStatus() == 0) {
            booking.setStatus(3);
            bookingMapper.updateById(booking);
            return Result.success("🗑️ 预约已取消");
        }

        // Case B: 已成功(1) -> 进入退款审核(4)
        if (booking.getStatus() == 1) {
            booking.setStatus(4); // 状态 4 代表退款审核中
            bookingMapper.updateById(booking);
            return Result.success("💸 退款申请已提交，请耐心等待审核");
        }

        return Result.error("400", "当前状态不支持取消");
    }

    /**
     * 5. 获取全馆所有预约记录
     */
    @GetMapping("/all")
    public Result<List<Booking>> getAllBookings() {
        try {
            QueryWrapper<Booking> query = new QueryWrapper<>();
            query.orderByDesc("create_time");
            return Result.success(bookingMapper.selectList(query));
        } catch (Exception e) {
            return Result.error("500", "获取数据失败");
        }
    }

    /**
     * 6. 审批操作 (含退费逻辑)
     */
    @PostMapping("/audit")
    @Transactional
    public Result<?> auditBooking(@RequestBody Map<String, Object> params) {
        try {
            Long id = Long.valueOf(params.get("id").toString());
            Integer action = (Integer) params.get("status"); // 1=通过/同意, 2=驳回/拒绝

            Booking booking = bookingMapper.selectById(id);
            if (booking == null) return Result.error("404", "记录不存在");

            // 场景 1: 审核新预约 (Status 0)
            if (booking.getStatus() == 0) {
                booking.setStatus(action);
            }
            // 场景 2: 审核退款申请 (Status 4)
            else if (booking.getStatus() == 4) {
                if (action == 1) {
                    // 同意退款 -> 设为已取消(3) + 退还金额
                    Venue venue = venueMapper.selectById(booking.getVenueId());
                    long hours = Duration.between(booking.getStartTime(), booking.getEndTime()).toHours();
                    if (hours < 1) hours = 1;
                    BigDecimal refundAmount = venue.getPrice().multiply(new BigDecimal(hours));

                    User user = userMapper.selectById(booking.getUserId());
                    if (user != null) {
                        if (user.getBalance() == null) user.setBalance(BigDecimal.ZERO);
                        user.setBalance(user.getBalance().add(refundAmount));
                        userMapper.updateById(user);
                    }

                    booking.setStatus(3);
                } else {
                    // 拒绝退款 -> 恢复为已成功(1)
                    booking.setStatus(1);
                }
            } else {
                return Result.error("400", "该状态无需审核");
            }

            bookingMapper.updateById(booking);
            return Result.success("操作成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("500", "审核失败: " + e.getMessage());
        }
    }

    /**
     * 7. 删除预约记录 (学生端 - 仅限删除历史或已取消的记录)
     */
    @PostMapping("/delete/{id}")
    public Result<?> deleteBooking(@PathVariable Long id) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) return Result.error("404", "记录不存在");

        boolean canDelete = false;

        // 允许删除的状态：2=已驳回, 3=已取消
        if (booking.getStatus() == 2 || booking.getStatus() == 3) {
            canDelete = true;
        }
        // 允许删除的状态：1=已成功 但时间已过 (历史记录)
        else if (booking.getStatus() == 1) {
            LocalDateTime bookingEndDateTime = LocalDateTime.of(booking.getBookingDate(), booking.getEndTime());
            if (LocalDateTime.now().isAfter(bookingEndDateTime)) {
                canDelete = true;
            }
        }

        if (!canDelete) {
            return Result.error("400", "当前订单正在进行中或审核中，不可删除");
        }

        bookingMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * 8. 获取场地预约统计数据 (管理员端 - 数据看板)
     * 新增接口，用于统计各场地的预约数量
     */
    @GetMapping("/stats")
    public Result<List<Map<String, Object>>> getStats() {
        // 调用 Mapper 中新增的自定义统计方法
        List<Map<String, Object>> list = bookingMapper.countBookingsByVenue();
        return Result.success(list);
    }
}