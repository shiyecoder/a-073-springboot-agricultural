package com.farm.product.controller;

import com.farm.product.entity.SysUser;
import com.farm.product.service.SysUserService;
import com.farm.product.util.Result;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 个人中心控制器
 * 提供当前登录用户的信息查询、资料修改、密码修改、头像更新功能
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    @Resource
    private SysUserService userService;

    /**
     * 获取当前登录用户信息
     * 从JWT拦截器设置的请求属性中获取用户ID
     */
    @GetMapping("/info")
    public Result<SysUser> info(HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            SysUser user = userService.findById(userId.longValue());
            if (user != null) {
                user.setPassword(null);
            }
            return Result.success(user);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新个人资料（昵称、手机号）
     */
    @PostMapping("/update")
    public Result<?> update(@RequestBody SysUser user, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            user.setId(userId.longValue());
            userService.updateProfile(user);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改密码
     * 验证旧密码后更新为新密码
     */
    @PostMapping("/updatePassword")
    public Result<?> updatePassword(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            String oldPassword = params.get("oldPassword");
            String newPassword = params.get("newPassword");

            if (oldPassword == null || newPassword == null) {
                return Result.error("旧密码和新密码不能为空");
            }

            userService.updatePassword(userId.longValue(), oldPassword, newPassword);
            return Result.success("密码修改成功", null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新头像
     * 接收头像URL路径并更新到用户信息中
     */
    @PostMapping("/updateAvatar")
    public Result<?> updateAvatar(@RequestBody Map<String, String> params, HttpServletRequest request) {
        try {
            Integer userId = (Integer) request.getAttribute("userId");
            String avatar = params.get("avatar");

            if (avatar == null || avatar.isEmpty()) {
                return Result.error("头像地址不能为空");
            }

            userService.updateAvatar(userId.longValue(), avatar);
            return Result.success("头像更新成功", null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
