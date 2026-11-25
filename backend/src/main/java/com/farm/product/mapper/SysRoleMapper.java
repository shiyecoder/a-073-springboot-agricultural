package com.farm.product.mapper;

import com.farm.product.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统角色 Mapper 接口
 */
@Mapper
public interface SysRoleMapper {

    /**
     * 分页查询角色列表（支持角色名筛选）
     *
     * @param roleName 角色名称（模糊查询）
     * @return 角色列表
     */
    List<SysRole> findList(@Param("roleName") String roleName);

    /**
     * 根据ID查询角色
     *
     * @param id 角色ID
     * @return 角色信息，不存在返回 null
     */
    SysRole findById(@Param("id") Long id);

    /**
     * 查询所有角色
     *
     * @return 角色列表
     */
    List<SysRole> findAll();

    /**
     * 新增角色
     *
     * @param role 角色实体
     * @return 影响行数
     */
    int insert(SysRole role);

    /**
     * 更新角色信息
     *
     * @param role 角色实体
     * @return 影响行数
     */
    int update(SysRole role);

    /**
     * 根据ID删除角色
     *
     * @param id 角色ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
}
