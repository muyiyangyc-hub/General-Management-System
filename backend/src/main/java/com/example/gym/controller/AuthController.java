package com.example.gym.controller;
//登录注册
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.gym.common.Result;
import com.example.gym.entity.User;
import com.example.gym.entity.PwdResetApply;
import com.example.gym.mapper.UserMapper;
import com.example.gym.mapper.PwdResetApplyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/auth") // 确保类级别的路径是 /auth
@CrossOrigin // 允许跨域
public class AuthController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PwdResetApplyMapper pwdResetApplyMapper;

    /**
     * 登录接口
     * 路径: POST /auth/login
     */
    @PostMapping("/login")
    public Result<User> login(@RequestBody User loginUser) {
        if (loginUser.getUsername() == null || loginUser.getPassword() == null) {
            return Result.error("400", "账号或密码不能为空");
        }

        // 查询数据库
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", loginUser.getUsername());
        queryWrapper.eq("password", loginUser.getPassword());

        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            return Result.error("401", "账号或密码错误");
        }

        // 登录成功，返回用户信息
        // 实际项目中这里应该生成 Token，为了简化，直接返回用户信息
        return Result.success(user);
    }

    /**
     * 注册接口 (可选)
     * 路径: POST /auth/register
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        // 1. 校验必填项
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("400", "账号和密码不能为空");
        }

        // 2. 检查账号是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", user.getUsername());
        if (userMapper.selectCount(queryWrapper) > 0) {
            return Result.error("400", "该账号已存在，请直接登录");
        }

        // 3. 设置默认值
        if (user.getName() == null || user.getName().isEmpty()) {
            user.setName(user.getUsername()); // 默认昵称同账号
        }
        if (user.getRoleKey() == null) {
            user.setRoleKey("student"); // 默认注册为学生
        }
        user.setCreateTime(LocalDateTime.now());

        // 4. 插入数据库
        userMapper.insert(user);
        return Result.success("注册成功");
    }

    /**
     * 处理找回密码申请的接口
     * 路径: POST /auth/forgot-password
     */
    @PostMapping("/forgot-password")
    public Result<?> forgotPassword(@RequestBody Map<String, String> request) {
        String account = request.get("account");
        if (account == null || account.trim().isEmpty()) {
            return Result.error("400", "账号或手机号不能为空");
        }

        // 检查该账号或手机号是否在用户表中存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        // 允许用户输入账号或者手机号找回
        queryWrapper.eq("username", account).or().eq("phone", account);

        if (userMapper.selectCount(queryWrapper) == 0) {
            return Result.error("404", "系统中未找到该账号信息，请核对后重试");
        }

        // 保存申请记录
        PwdResetApply apply = new PwdResetApply();
        apply.setAccount(account);
        pwdResetApplyMapper.insertApply(apply);

        return Result.success("申请已提交，请等待管理员审核");
    }
}