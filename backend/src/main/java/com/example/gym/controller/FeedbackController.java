package com.example.gym.controller;
//意见反馈
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.gym.common.Result;
import com.example.gym.entity.Feedback;
import com.example.gym.mapper.FeedbackMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin
public class FeedbackController {

    @Autowired
    private FeedbackMapper feedbackMapper;

    // 1. 提交反馈 (学生端)
    @PostMapping("/add")
    public Result<?> add(@RequestBody Feedback feedback) {
        // --- 🟢 调试日志：如果控制台没看到这句话，说明请求根本没发过来 ---
        System.out.println("============== 收到提交反馈请求 ==============");
        System.out.println("标题: " + feedback.getTitle());
        System.out.println("内容: " + feedback.getContent());

        try {
            feedback.setStatus(0);
            feedback.setCreateTime(LocalDateTime.now());

            int rows = feedbackMapper.insert(feedback);
            System.out.println("数据库插入结果 (rows): " + rows);

            if (rows > 0) {
                return Result.success("提交成功");
            } else {
                return Result.error("500", "数据库插入失败");
            }
        } catch (Exception e) {
            e.printStackTrace(); // 打印详细错误堆栈
            return Result.error("500", "后端异常: " + e.getMessage());
        }
    }

    // 2. 获取所有反馈列表 (管理员端)
    @GetMapping("/list")
    public Result<List<Feedback>> list() {
        System.out.println("============== 管理员查询列表 ==============");
        QueryWrapper<Feedback> query = new QueryWrapper<>();
        query.orderByDesc("create_time");
        return Result.success(feedbackMapper.selectList(query));
    }

    // 3. 标记处理
    @PostMapping("/handle/{id}")
    public Result<?> handle(@PathVariable Long id) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback != null) {
            feedback.setStatus(1);
            feedbackMapper.updateById(feedback);
            return Result.success("操作成功");
        }
        return Result.error("404", "记录不存在");
    }
}