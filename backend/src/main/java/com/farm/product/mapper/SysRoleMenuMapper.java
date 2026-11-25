package com.farm.product.mapper;

import com.farm.product.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色菜单关联 Mapper 接口
 */
@Mapper
public interface SysRoleMenuMapper {

    /**
     * 根据角色ID查询该角色关联的菜单
     *
     * @param roleId 角色ID
     * @return 角色菜单关联列表
     */
    List<SysRoleMenu> findByRoleId(@Param("roleId") Long roleId);

    /**
     * 新增角色菜单关联
     *
     * @param roleMenu 角色菜单关联实体
     * @return 影响行数
     */
    int insert(SysRoleMenu roleMenu);

    /**
     * 根据角色ID删除该角色所有菜单关联
     *
     * @param roleId 角色ID
     * @return 影响行数
     */
    int deleteByRoleId(@Param("roleId") Long roleId);
}
