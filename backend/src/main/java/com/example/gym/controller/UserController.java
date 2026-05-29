package com.example.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.gym.common.Result;
import com.example.gym.entity.User;
import com.example.gym.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserMapper userMapper;

    /**
     * 1. 获取用户列表
     * 支持按姓名模糊查询，按角色筛选
     */
    @GetMapping("/list")
    public Result<List<User>> getUserList(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String role
    ) {
        QueryWrapper<User> query = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            query.like("name", name);
        }
        if (role != null && !role.isEmpty() && !role.equals("all")) {
            query.eq("role_key", role);
        }
        query.orderByDesc("create_time");
        return Result.success(userMapper.selectList(query));
    }

    /**
     * 2. 根据ID获取详情 (用于前端个人中心刷新余额和头像)
     * GET /api/user/{id}
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user != null) {
            user.setPassword(null); // 脱敏，不返回密码
            return Result.success(user);
        }
        return Result.error("404", "用户不存在");
    }

    /**
     * 3. 充值接口
     * POST /api/user/recharge
     * body: { "id": 1, "amount": 100 }
     */
    @PostMapping("/recharge")
    @Transactional(rollbackFor = Exception.class) // 添加事务控制，防止异常导致数据不一致
    public Result<?> recharge(@RequestBody Map<String, Object> params) {
        try {
            // 兼容前端可能传 id 或 userId
            Object idObj = params.get("id");
            if (idObj == null) idObj = params.get("userId");

            if (idObj == null) {
                return Result.error("400", "用户ID不能为空");
            }

            Long id = Long.valueOf(idObj.toString());
            BigDecimal amount = new BigDecimal(params.get("amount").toString());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("400", "充值金额必须大于0");
            }

            User user = userMapper.selectById(id);
            if (user == null) return Result.error("404", "用户不存在");

            // 初始化余额防止空指针
            if (user.getBalance() == null) user.setBalance(BigDecimal.ZERO);

            // 增加余额
            user.setBalance(user.getBalance().add(amount));

            userMapper.updateById(user);

            user.setPassword(null);
            return Result.success(user); // 返回更新后的用户信息，方便前端更新状态
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("500", "充值失败: " + e.getMessage());
        }
    }

    /**
     * 4. 新增用户 (管理员用)
     */
    @PostMapping("/add")
    public Result<?> addUser(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null || user.getRoleKey() == null) {
            return Result.error("400", "账号、密码和角色不能为空");
        }

        QueryWrapper<User> check = new QueryWrapper<>();
        check.eq("username", user.getUsername());
        if (userMapper.selectCount(check) > 0) {
            return Result.error("400", "该账号已存在");
        }

        // 默认余额
        if (user.getBalance() == null) {
            user.setBalance(BigDecimal.ZERO);
        }

        // 默认昵称
        if (user.getName() == null || user.getName().isEmpty()) {
            user.setName(user.getUsername());
        }

        user.setCreateTime(LocalDateTime.now());
        int rows = userMapper.insert(user);
        return rows > 0 ? Result.success("添加成功") : Result.error("500", "添加失败");
    }

    /**
     * 5. 修改用户 (个人中心修改资料 / 管理员修改用户)
     */
    @PostMapping("/update")
    public Result<?> updateUser(@RequestBody User user) {
        if (user.getId() == null) {
            return Result.error("400", "ID不能为空");
        }
        // 如果密码为空字符串，设为null，MyBatisPlus则不会更新该字段
        if (user.getPassword() != null && user.getPassword().isEmpty()) {
            user.setPassword(null);
        }

        int rows = userMapper.updateById(user);
        return rows > 0 ? Result.success("修改成功") : Result.error("500", "修改失败");
    }

    /**
     * 6. 删除用户 (管理员用)
     */
    @PostMapping("/delete/{id}")
    public Result<?> deleteUser(@PathVariable Long id) {
        if (id == 1L) {
            return Result.error("400", "超级管理员不可删除");
        }
        int rows = userMapper.deleteById(id);
        return rows > 0 ? Result.success("删除成功") : Result.error("500", "删除失败");
    }
}