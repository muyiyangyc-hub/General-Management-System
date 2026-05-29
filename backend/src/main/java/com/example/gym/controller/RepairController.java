package com.example.gym.controller;
//设备维修
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.gym.common.Result;
import com.example.gym.entity.Repair;
// 删除了 Venue 和 VenueMapper 的引入，因为不再需要后端一刀切封锁场地
import com.example.gym.mapper.RepairMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repair")
@CrossOrigin
public class RepairController {

    @Autowired
    private RepairMapper repairMapper;

    /**
     * 1. 提交报修 (学生/老师)
     * POST /api/repair/add
     */
    @PostMapping("/add")
    public Result<?> addRepair(@RequestBody Repair repair) {
        try {
            if (repair.getTitle() == null || repair.getContent() == null) {
                return Result.error("400", "标题和描述不能为空");
            }
            // 设置默认值
            repair.setStatus(0); // 默认待处理
            repair.setCreateTime(LocalDateTime.now());

            int rows = repairMapper.insert(repair);
            if (rows > 0) {
                // 【修改】：删除了以前把整个场地设为 0 (不可用) 的代码
                // 现在完全交由前端 VenueBooking.vue 来实现“局部子场地封锁”
                return Result.success("报修提交成功");
            } else {
                return Result.error("500", "数据库写入失败");
            }
        } catch (Exception e) {
            e.printStackTrace(); // 关键：在后端控制台打印错误详情
            return Result.error("500", "系统错误: " + e.getMessage());
        }
    }

    /**
     * 2. 获取报修列表 (维修工/管理员)
     * GET /api/repair/list?status=0 (可选筛选)
     */
    @GetMapping("/list")
    public Result<List<Repair>> getList(@RequestParam(required = false) Integer status) {
        try {
            QueryWrapper<Repair> query = new QueryWrapper<>();
            if (status != null) {
                query.eq("status", status);
            }
            query.orderByDesc("create_time");
            return Result.success(repairMapper.selectList(query));
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("500", "获取列表失败");
        }
    }

    /**
     * 3. 获取我的报修 (学生查看自己的记录)
     * GET /api/repair/my?userId=1
     */
    @GetMapping("/my")
    public Result<List<Repair>> getMyRepairs(@RequestParam Long userId) {
        try {
            QueryWrapper<Repair> query = new QueryWrapper<>();
            query.eq("user_id", userId).orderByDesc("create_time");
            return Result.success(repairMapper.selectList(query));
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("500", "获取个人记录失败");
        }
    }

    /**
     * 4. 更新维修状态 (维修工)
     * POST /api/repair/status
     */
    @PostMapping("/status")
    public Result<?> updateStatus(@RequestBody Map<String, Object> params) {
        try {
            Long id = Long.valueOf(params.get("id").toString());
            Integer status = (Integer) params.get("status");

            Repair repair = repairMapper.selectById(id);
            if (repair == null) return Result.error("404", "工单不存在");

            repair.setStatus(status);
            repair.setUpdateTime(LocalDateTime.now());

            repairMapper.updateById(repair);

            // 【修改】：同样删除了维修完工后将场地设为 1 的代码，因为现在场地本身就不会被后端关闭了

            return Result.success("状态更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("500", "更新失败: " + e.getMessage());
        }
    }
}