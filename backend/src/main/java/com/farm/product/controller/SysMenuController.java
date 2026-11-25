package com.farm.product.controller;

import com.farm.product.entity.SysMenu;
import com.farm.product.entity.SysUser;
import com.farm.product.service.SysMenuService;
import com.farm.product.service.SysUserService;
import com.farm.product.util.Result;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * 系统菜单管理控制器
 * 提供菜单的增删改查及菜单树构建功能
 */
@RestController
@RequestMapping("/api/system/menu")
public class SysMenuController {

    @Resource
    private SysMenuService menuService;

    @Resource
    private SysUserService userService;

    /**
     * 查询所有菜单列表（树形结构）
     * 用于菜单管理页面展示
     */
    @GetMapping("/list")
    public Result<List<SysMenu>> list() {
        try {
            List<SysMenu> tree = menuService.findAll();
            return Result.success(tree);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前登录用户的菜单列表（树形结构）
     * 根据用户角色ID查询对应的菜单权限
     */
    @GetMapping("/userMenus")
    public Result<List<SysMenu>> userMenus(HttpServletRequest request) {
        try {
            // 从JWT拦截器设置的请求属性中获取当前用户ID
            Integer userId = (Integer) request.getAttribute("userId");
            SysUser user = userService.findById(userId.longValue());

            if (user == null || user.getRoleId() == null) {
                return Result.success(new ArrayList<>());
            }

            // 根据角色ID查询菜单
            List<SysMenu> tree = menuService.findByRoleId(user.getRoleId());
            return Result.success(tree);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询菜单详情
     */
    @GetMapping("/{id}")
    public Result<SysMenu> getById(@PathVariable Long id) {
        try {
            // findAll返回树形结构，这里需要遍历查找；但原接口用menuMapper.findById
            // 由于SysMenuService没有findById方法，保留通过findAll遍历查找
            List<SysMenu> allMenus = menuService.findAll();
            SysMenu menu = findMenuInTree(allMenus, id);
            return Result.success(menu);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存菜单（新增或修改）
     * id为空时新增，不为空时修改
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody SysMenu menu) {
        try {
            menuService.save(menu);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除菜单
     * 同时删除其子菜单
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            menuService.delete(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 在菜单树中递归查找指定ID的菜单
     */
    private SysMenu findMenuInTree(List<SysMenu> menus, Long id) {
        for (SysMenu menu : menus) {
            if (id.equals(menu.getId())) {
                return menu;
            }
            if (menu.getChildren() != null) {
                SysMenu found = findMenuInTree(menu.getChildren(), id);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
