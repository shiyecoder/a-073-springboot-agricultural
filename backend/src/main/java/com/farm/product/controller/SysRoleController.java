package com.farm.product.controller;

import com.farm.product.entity.SysRole;
import com.farm.product.service.SysMenuService;
import com.farm.product.service.SysRoleService;
import com.farm.product.util.PageResult;
import com.farm.product.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 系统角色管理控制器
 * 提供角色的增删改查、分页查询及菜单权限分配功能
 */
@RestController
@RequestMapping("/api/system/role")
public class SysRoleController {

    @Resource
    private SysRoleService roleService;

    @Resource
    private SysMenuService menuService;

    /**
     * 分页查询角色列表
     * 支持按角色名称筛选
     */
    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String roleName) {
        try {
            PageHelper.startPage(pageNum, pageSize);
            List<SysRole> list = roleService.findList(roleName);
            PageInfo<SysRole> pageInfo = new PageInfo<>(list);

            PageResult<SysRole> pageResult = new PageResult<>();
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
     * 根据ID查询角色详情
     */
    @GetMapping("/{id}")
    public Result<SysRole> getById(@PathVariable Long id) {
        try {
            SysRole role = roleService.findById(id);
            return Result.success(role);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询所有角色（用于下拉选择框）
     */
    @GetMapping("/all")
    public Result<List<SysRole>> all() {
        try {
            List<SysRole> list = roleService.findAll();
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存角色（新增或修改）
     * id为空时新增，不为空时修改
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody SysRole role) {
        try {
            roleService.save(role);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除角色
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            roleService.delete(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 为角色分配菜单权限
     * 先删除该角色的所有菜单权限，再批量插入新的菜单权限
     */
    @SuppressWarnings("unchecked")
    @PostMapping("/assignMenus")
    public Result<?> assignMenus(@RequestBody Map<String, Object> params) {
        try {
            Long roleId = Long.valueOf(params.get("roleId").toString());
            List<Integer> menuIdList = (List<Integer>) params.get("menuIds");

            List<Long> menuIds = null;
            if (menuIdList != null) {
                menuIds = new java.util.ArrayList<>();
                for (Integer menuId : menuIdList) {
                    menuIds.add(menuId.longValue());
                }
            }

            roleService.assignMenus(roleId, menuIds);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询角色已分配的菜单ID列表
     * 用于菜单权限分配时的回显
     */
    @GetMapping("/menuIds/{roleId}")
    public Result<List<Long>> getMenuIds(@PathVariable Long roleId) {
        try {
            List<Long> menuIds = menuService.findMenuIdsByRoleId(roleId);
            return Result.success(menuIds);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
