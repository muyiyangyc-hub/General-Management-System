package com.example.gym.controller;
//密码重置
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.gym.common.Result;
import com.example.gym.entity.PwdResetApply;
import com.example.gym.entity.User;
import com.example.gym.mapper.PwdResetApplyMapper;
import com.example.gym.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/pwd-reset")
@CrossOrigin
public class PwdResetController {

    @Autowired
    private PwdResetApplyMapper pwdResetApplyMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 获取申请列表 (支持按状态过滤)
     */
    @GetMapping("/list")
    public Result<List<PwdResetApply>> getList(@RequestParam(required = false) Integer status) {
        List<PwdResetApply> list = pwdResetApplyMapper.selectList(status);
        return Result.success(list);
    }

    /**
     * 处理重置申请
     */
    @PostMapping("/handle")
    public Result<?> handleApply(@RequestBody Map<String, Object> params) {
        if (params.get("id") == null || params.get("status") == null || params.get("account") == null) {
            return Result.error("400", "参数不完整");
        }

        Long id = Long.valueOf(params.get("id").toString());
        String account = params.get("account").toString();
        Integer status = Integer.valueOf(params.get("status").toString());

        // 1. 更新申请表的状态 (1-已重置, 2-已拒绝)
        pwdResetApplyMapper.updateStatus(id, status);

        // 2. 如果管理员同意重置 (status == 1)，则将该用户密码修改为默认密码 123456
        if (status == 1) {
            UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
            // 兼容账号和手机号的重置
            updateWrapper.eq("username", account).or().eq("phone", account);
            updateWrapper.set("password", "123456");
            userMapper.update(null, updateWrapper);
        }

        return Result.success("处理成功");
    }
}