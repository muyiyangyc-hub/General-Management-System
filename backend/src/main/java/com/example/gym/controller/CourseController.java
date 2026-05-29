package com.example.gym.controller;
//课程管理
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.gym.common.Result;
import com.example.gym.entity.Course;
import com.example.gym.entity.CourseOrder;
import com.example.gym.entity.User;
import com.example.gym.mapper.CourseMapper;
import com.example.gym.mapper.CourseOrderMapper;
import com.example.gym.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/course")
@CrossOrigin
public class CourseController {

    @Autowired
    private CourseMapper courseMapper;
    @Autowired
    private CourseOrderMapper courseOrderMapper;
    @Autowired
    private UserMapper userMapper;

    // 1. 获取课程列表
    @GetMapping("/list")
    public Result<List<Course>> getList(@RequestParam(required = false) Long coachId) {
        QueryWrapper<Course> query = new QueryWrapper<>();
        if (coachId != null) query.eq("coach_id", coachId);
        query.orderByAsc("start_time");
        return Result.success(courseMapper.selectList(query));
    }

    // 2. 发布新课程
    @PostMapping("/add")
    public Result<?> addCourse(@RequestBody Course course) {
        course.setEnrolled(0);
        course.setStatus(1);
        course.setCreateTime(LocalDateTime.now());
        int rows = courseMapper.insert(course);
        return rows > 0 ? Result.success("发布成功") : Result.error("500", "发布失败");
    }

    // 3. 修改课程信息
    @PostMapping("/update")
    public Result<?> updateCourse(@RequestBody Course course) {
        course.setEnrolled(null); course.setCreateTime(null);
        int rows = courseMapper.updateById(course);
        return rows > 0 ? Result.success("修改成功") : Result.error("500", "修改失败");
    }

    // 4. 报名课程 (含扣费)
    @PostMapping("/book")
    @Transactional
    public Result<?> bookCourse(@RequestBody CourseOrder order) {
        Course course = courseMapper.selectById(order.getCourseId());
        if (course == null) return Result.error("404", "课程不存在");
        if (course.getEnrolled() >= course.getCapacity()) return Result.error("400", "名额已满");

        QueryWrapper<CourseOrder> check = new QueryWrapper<>();
        check.eq("course_id", order.getCourseId())
                .eq("student_id", order.getStudentId())
                .eq("status", 1);
        if (courseOrderMapper.selectCount(check) > 0) return Result.error("400", "请勿重复报名");

        User student = userMapper.selectById(order.getStudentId());
        if (student == null) return Result.error("404", "用户不存在");
        if (student.getBalance() == null) student.setBalance(BigDecimal.ZERO);
        if (student.getBalance().compareTo(course.getPrice()) < 0) return Result.error("400", "余额不足");

        student.setBalance(student.getBalance().subtract(course.getPrice()));
        userMapper.updateById(student);

        order.setPrice(course.getPrice());
        order.setStatus(1);
        order.setCreateTime(LocalDateTime.now());
        courseOrderMapper.insert(order);

        course.setEnrolled(course.getEnrolled() + 1);
        courseMapper.updateById(course);

        return Result.success("报名成功，已扣费");
    }

    // 5. 获取我的课程
    @GetMapping("/my")
    public Result<List<Map<String, Object>>> getMyCourses(@RequestParam Long studentId) {
        QueryWrapper<CourseOrder> query = new QueryWrapper<>();
        query.eq("student_id", studentId).orderByDesc("create_time");
        List<CourseOrder> orders = courseOrderMapper.selectList(query);
        if (orders.isEmpty()) return Result.success(new ArrayList<>());

        List<Long> courseIds = orders.stream().map(CourseOrder::getCourseId).collect(Collectors.toList());
        List<Course> courses = courseMapper.selectBatchIds(courseIds);

        List<Map<String, Object>> result = new ArrayList<>();
        for (CourseOrder order : orders) {
            Course c = courses.stream().filter(i -> i.getId().equals(order.getCourseId())).findFirst().orElse(null);
            if (c != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("orderId", order.getId());
                map.put("status", order.getStatus());
                map.put("course", c);
                map.put("orderTime", order.getCreateTime());
                map.put("cancelReason", order.getCancelReason());
                result.add(map);
            }
        }
        return Result.success(result);
    }

    /**
     * 6. 获取课程学员 (升级版)
     * 返回结构包含：学生信息 + 订单状态 + 退课理由
     */
    @GetMapping("/students")
    public Result<List<Map<String, Object>>> getCourseStudents(@RequestParam Long courseId) {
        QueryWrapper<CourseOrder> query = new QueryWrapper<>();
        // 查询 已报名(1) 和 审核中(2) 的记录
        query.eq("course_id", courseId).in("status", 1, 2);
        List<CourseOrder> orders = courseOrderMapper.selectList(query);

        if (orders.isEmpty()) return Result.success(new ArrayList<>());

        List<Long> studentIds = orders.stream().map(CourseOrder::getStudentId).collect(Collectors.toList());
        List<User> users = userMapper.selectBatchIds(studentIds);

        List<Map<String, Object>> result = new ArrayList<>();
        for (CourseOrder order : orders) {
            User u = users.stream().filter(user -> user.getId().equals(order.getStudentId())).findFirst().orElse(null);
            if (u != null) {
                Map<String, Object> map = new HashMap<>();
                map.put("orderId", order.getId());
                map.put("status", order.getStatus()); // 1=正常, 2=申请退课
                map.put("cancelReason", order.getCancelReason());
                map.put("studentName", u.getName());
                map.put("studentPhone", u.getPhone());
                map.put("studentNo", u.getUsername());
                result.add(map);
            }
        }
        return Result.success(result);
    }

    // 7. 下架课程
    @PostMapping("/delete/{id}")
    public Result<?> deleteCourse(@PathVariable Long id) {
        QueryWrapper<CourseOrder> check = new QueryWrapper<>();
        check.eq("course_id", id).eq("status", 1);
        if (courseOrderMapper.selectCount(check) > 0) return Result.error("400", "已有学生报名，无法下架");
        courseMapper.deleteById(id);
        return Result.success("下架成功");
    }

    /**
     * 8. 学生申请退课 (状态变更为 2)
     * POST /api/course/cancel
     * body: { "orderId": 1, "reason": "没时间" }
     */
    @PostMapping("/cancel")
    public Result<?> applyRefund(@RequestBody Map<String, Object> params) {
        Long orderId = Long.valueOf(params.get("orderId").toString());
        String reason = (String) params.get("reason");

        CourseOrder order = courseOrderMapper.selectById(orderId);
        if (order == null) return Result.error("404", "订单不存在");
        if (order.getStatus() != 1) return Result.error("400", "当前状态无法申请退课");

        order.setStatus(2); // 2 = 退课审核中
        order.setCancelReason(reason);
        courseOrderMapper.updateById(order);

        return Result.success("申请提交成功，请等待教练审核");
    }

    /**
     * 9. 教练审核退课 (新增接口)
     * POST /api/course/auditRefund
     * body: { "orderId": 1, "pass": true }
     */
    @PostMapping("/auditRefund")
    @Transactional
    public Result<?> auditRefund(@RequestBody Map<String, Object> params) {
        Long orderId = Long.valueOf(params.get("orderId").toString());
        Boolean pass = (Boolean) params.get("pass");

        CourseOrder order = courseOrderMapper.selectById(orderId);
        if (order == null || order.getStatus() != 2) return Result.error("400", "无效的申请");

        if (pass) {
            // 同意退款：状态变0，退钱，人数-1
            order.setStatus(0);

            // 退钱
            User student = userMapper.selectById(order.getStudentId());
            if (student != null && order.getPrice() != null) {
                if (student.getBalance() == null) student.setBalance(BigDecimal.ZERO);
                student.setBalance(student.getBalance().add(order.getPrice()));
                userMapper.updateById(student);
            }

            // 人数-1
            Course course = courseMapper.selectById(order.getCourseId());
            if (course != null && course.getEnrolled() > 0) {
                course.setEnrolled(course.getEnrolled() - 1);
                courseMapper.updateById(course);
            }
        } else {
            // 拒绝退款：状态回滚为1
            order.setStatus(1);
        }

        courseOrderMapper.updateById(order);
        return Result.success(pass ? "已同意退款" : "已驳回申请");
    }
}