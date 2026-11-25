package com.farm.product.service;

import com.farm.product.entity.SysRole;

import java.util.List;

/**
 * 系统角色服务接口
 * 提供角色的增删改查及菜单权限分配功能
 */
public interface SysRoleService {

    /**
     * 条件查询角色列表
     * @param roleName 角色名称（模糊查询）
     * @return 角色列表
     */
    List<SysRole> findList(String roleName);

    /**
     * 根据ID查询角色
     * @param id 角色ID
     * @return 角色信息
     */
    SysRole findById(Long id);

    /**
     * 查询所有角色（用于下拉选择）
     * @return 角色列表
     */
    List<SysRole> findAll();

    /**
     * 新增或修改角色
     * @param sysRole 角色信息
     */
    void save(SysRole sysRole);

    /**
     * 删除角色
     * @param id 角色ID
     */
    void delete(Long id);

    /**
     * 为角色分配菜单权限
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);
}
