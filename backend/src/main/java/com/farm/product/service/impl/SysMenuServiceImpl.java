package com.farm.product.service.impl;

import com.farm.product.entity.SysMenu;
import com.farm.product.mapper.SysMenuMapper;
import com.farm.product.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统菜单服务实现类
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    /**
     * 查询所有菜单并构建树形结构
     */
    @Override
    public List<SysMenu> findAll() {
        List<SysMenu> allMenus = sysMenuMapper.findAll();
        return buildTree(allMenus);
    }

    /**
     * 根据角色ID查询菜单树（过滤掉"菜单管理"菜单，id=5）
     */
    @Override
    public List<SysMenu> findByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.findByRoleId(roleId);
        List<SysMenu> filtered = menus.stream()
                .filter(menu -> !Long.valueOf(5L).equals(menu.getId()))
                .collect(Collectors.toList());
        return buildTree(filtered);
    }

    /**
     * 根据角色ID查询菜单ID列表（过滤掉id=5，用于权限分配复选框回显）
     */
    @Override
    public List<Long> findMenuIdsByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.findByRoleId(roleId);
        return menus.stream()
                .map(SysMenu::getId)
                .filter(id -> !Long.valueOf(5L).equals(id))
                .collect(Collectors.toList());
    }

    /**
     * 新增或修改菜单
     */
    @Override
    public void save(SysMenu sysMenu) {
        if (sysMenu.getId() == null) {
            sysMenu.setCreateTime(new Date());
            sysMenu.setUpdateTime(new Date());
            sysMenuMapper.insert(sysMenu);
        } else {
            sysMenu.setUpdateTime(new Date());
            sysMenuMapper.update(sysMenu);
        }
    }

    /**
     * 删除菜单及其所有子菜单
     */
    @Override
    public void delete(Long id) {
        sysMenuMapper.deleteByParentId(id);
        sysMenuMapper.deleteById(id);
    }

    /**
     * 构建菜单树形结构
     * 从扁平列表中筛选出顶级菜单（parentId=0），然后递归设置子菜单
     */
    private List<SysMenu> buildTree(List<SysMenu> allMenus) {
        List<SysMenu> roots = allMenus.stream()
                .filter(menu -> menu.getParentId() == null || menu.getParentId() == 0L)
                .collect(Collectors.toList());
        for (SysMenu root : roots) {
            root.setChildren(getChildren(root.getId(), allMenus));
        }
        return roots;
    }

    /**
     * 递归获取子菜单
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = allMenus.stream()
                .filter(menu -> parentId.equals(menu.getParentId()))
                .collect(Collectors.toList());
        for (SysMenu child : children) {
            child.setChildren(getChildren(child.getId(), allMenus));
        }
        return children;
    }
}
