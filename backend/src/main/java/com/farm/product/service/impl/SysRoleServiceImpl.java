package com.farm.product.service.impl;

import com.farm.product.entity.SysRole;
import com.farm.product.entity.SysRoleMenu;
import com.farm.product.mapper.SysRoleMapper;
import com.farm.product.mapper.SysRoleMenuMapper;
import com.farm.product.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 系统角色服务实现类
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    /**
     * 条件查询角色列表
     */
    @Override
    public List<SysRole> findList(String roleName) {
        return sysRoleMapper.findList(roleName);
    }

    /**
     * 根据ID查询角色
     */
    @Override
    public SysRole findById(Long id) {
        return sysRoleMapper.findById(id);
    }

    /**
     * 查询所有角色
     */
    @Override
    public List<SysRole> findAll() {
        return sysRoleMapper.findAll();
    }

    /**
     * 新增或修改角色
     */
    @Override
    public void save(SysRole sysRole) {
        if (sysRole.getId() == null) {
            sysRole.setCreateTime(new Date());
            sysRole.setUpdateTime(new Date());
            sysRoleMapper.insert(sysRole);
        } else {
            sysRole.setUpdateTime(new Date());
            sysRoleMapper.update(sysRole);
        }
    }

    /**
     * 删除角色
     */
    @Override
    public void delete(Long id) {
        sysRoleMapper.deleteById(id);
    }

    /**
     * 为角色分配菜单权限：先删除旧的关联关系，再批量插入新的
     */
    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        sysRoleMenuMapper.deleteByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                sysRoleMenuMapper.insert(roleMenu);
            }
        }
    }
}
