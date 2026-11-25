package com.farm.product.service;

import com.farm.product.entity.SysMenu;

import java.util.List;

/**
 * 系统菜单服务接口
 * 提供菜单的增删改查及树形结构构建功能
 */
public interface SysMenuService {

    /**
     * 查询所有菜单并构建树形结构
     * @return 菜单树列表
     */
    List<SysMenu> findAll();

    /**
     * 根据角色ID查询菜单并构建树形结构（过滤掉菜单管理，id=5）
     * @param roleId 角色ID
     * @return 菜单树列表
     */
    List<SysMenu> findByRoleId(Long roleId);

    /**
     * 根据角色ID查询已分配的菜单ID列表（用于权限分配时的复选框回显，过滤掉id=5）
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> findMenuIdsByRoleId(Long roleId);

    /**
     * 新增或修改菜单
     * @param sysMenu 菜单信息
     */
    void save(SysMenu sysMenu);

    /**
     * 删除菜单（同时删除子菜单）
     * @param id 菜单ID
     */
    void delete(Long id);
}
