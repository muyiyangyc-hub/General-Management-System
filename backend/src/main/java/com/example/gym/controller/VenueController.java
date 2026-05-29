package com.example.gym.controller;
//场地管理
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.gym.common.Result;
import com.example.gym.entity.Venue;
import com.example.gym.mapper.VenueMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/venue")
@CrossOrigin
public class VenueController {

    @Autowired
    private VenueMapper venueMapper;

    /**
     * 1. 获取场地列表 (学生端)
     * 修改：不再过滤 status=1，允许查询所有状态，以便前端展示维护中的场地
     */
    @GetMapping("/list")
    public Result<List<Venue>> getVenueList() {
        QueryWrapper<Venue> query = new QueryWrapper<>();
        // 移除 query.eq("status", 1); 让学生也能看到维护中的
        // 按照状态排序，开放的(1)排前面，维护的(0)排后面
        query.orderByDesc("status").orderByAsc("id");
        List<Venue> list = venueMapper.selectList(query);
        return Result.success(list);
    }

    /**
     * 2. 【管理员】获取所有场地
     */
    @GetMapping("/all")
    public Result<List<Venue>> getAllVenues() {
        return Result.success(venueMapper.selectList(null));
    }

    /**
     * 3. 【管理员】新增场地
     */
    @PostMapping("/add")
    public Result<?> addVenue(@RequestBody Venue venue) {
        if (venue.getName() == null || venue.getType() == null) {
            return Result.error("400", "场地名称和类型不能为空");
        }
        if (venue.getStatus() == null) {
            venue.setStatus(1);
        }
        int rows = venueMapper.insert(venue);
        return rows > 0 ? Result.success("添加成功") : Result.error("500", "添加失败");
    }

    /**
     * 4. 【管理员】修改场地信息
     */
    @PostMapping("/update")
    public Result<?> updateVenue(@RequestBody Venue venue) {
        if (venue.getId() == null) {
            return Result.error("400", "ID不能为空");
        }
        int rows = venueMapper.updateById(venue);
        return rows > 0 ? Result.success("修改成功") : Result.error("500", "修改失败");
    }

    /**
     * 5. 【管理员】删除场地
     */
    @PostMapping("/delete/{id}")
    public Result<?> deleteVenue(@PathVariable Long id) {
        int rows = venueMapper.deleteById(id);
        return rows > 0 ? Result.success("删除成功") : Result.error("500", "删除失败");
    }
}