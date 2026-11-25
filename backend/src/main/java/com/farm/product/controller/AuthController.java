package com.farm.product.controller;

import com.farm.product.entity.SysUser;
import com.farm.product.service.SysUserService;
import com.farm.product.util.JwtUtil;
import com.farm.product.util.Result;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器
 * 处理用户登录、注册相关接口
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private SysUserService userService;

    /**
     * 用户登录
     * 验证用户名密码，返回JWT令牌和用户信息
     */
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> params) {
        try {
            String username = params.get("username");
            String password = params.get("password");

            if (username == null || password == null) {
                return Result.error("用户名和密码不能为空");
            }

            // 调用服务层进行登录验证（包含BCrypt密码校验）
            SysUser user = userService.login(username, password);

            // 生成JWT令牌
            String token = JwtUtil.generateToken(
                    user.getId().intValue(),
                    user.getUsername(),
                    user.getRoleId() != null ? user.getRoleId().intValue() : 0
            );

            // 返回令牌和用户信息
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", user);

            return Result.success("登录成功", data);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户注册
     * 创建新用户账号，默认角色为操作员
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser user) {
        try {
            userService.register(user);
            return Result.success("注册成功", null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
