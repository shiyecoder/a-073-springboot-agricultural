package com.farm.product.mapper;

import com.farm.product.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统菜单 Mapper 接口
 */
@Mapper
public interface SysMenuMapper {

    /**
     * 查询所有菜单
     *
     * @return 菜单列表
     */
    List<SysMenu> findAll();

    /**
     * 根据角色ID查询该角色拥有的菜单
     *
     * @param roleId 角色ID
     * @return 菜单列表
     */
    List<SysMenu> findByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据ID查询菜单
     *
     * @param id 菜单ID
     * @return 菜单信息，不存在返回 null
     */
    SysMenu findById(@Param("id") Long id);

    /**
     * 新增菜单
     *
     * @param menu 菜单实体
     * @return 影响行数
     */
    int insert(SysMenu menu);

    /**
     * 更新菜单信息
     *
     * @param menu 菜单实体
     * @return 影响行数
     */
    int update(SysMenu menu);

    /**
     * 根据ID删除菜单
     *
     * @param id 菜单ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);

    /**
     * 根据父级ID删除子菜单
     *
     * @param parentId 父级菜单ID
     * @return 影响行数
     */
    int deleteByParentId(@Param("parentId") Long parentId);
}
