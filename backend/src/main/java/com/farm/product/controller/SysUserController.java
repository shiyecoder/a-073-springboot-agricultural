package com.farm.product.controller;

import com.farm.product.entity.SysUser;
import com.farm.product.service.SysUserService;
import com.farm.product.util.PageResult;
import com.farm.product.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 系统用户管理控制器
 * 提供用户的增删改查及分页查询功能
 */
@RestController
@RequestMapping("/api/system/user")
public class SysUserController {

    @Resource
    private SysUserService userService;

    /**
     * 分页查询用户列表
     * 支持按用户名、手机号、角色ID、状态筛选
     */
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Long roleId,
            @RequestParam(required = false) Integer status) {
        try {
            PageHelper.startPage(pageNum, pageSize);
            List<SysUser> list = userService.findList(username, phone, roleId, status);
            PageInfo<SysUser> pageInfo = new PageInfo<>(list);

            PageResult<SysUser> pageResult = new PageResult<>();
            pageResult.setList(pageInfo.getList());
            pageResult.setTotal(pageInfo.getTotal());
            pageResult.setPageNum(pageNum);
            pageResult.setPageSize(pageSize);

            return Result.success(pageResult);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询用户详情
     */
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        try {
            SysUser user = userService.findById(id);
            return Result.success(user);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存用户（新增或修改）
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody SysUser user) {
        try {
            userService.save(user);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除用户
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            userService.delete(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
