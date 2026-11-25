package com.farm.product.mapper;

import com.farm.product.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统用户 Mapper 接口
 */
@Mapper
public interface SysUserMapper {

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息，不存在返回 null
     */
    SysUser findByUsername(@Param("username") String username);

    /**
     * 根据ID查询用户
     *
     * @param id 用户ID
     * @return 用户信息，不存在返回 null
     */
    SysUser findById(@Param("id") Long id);

    /**
     * 分页查询用户列表（支持多条件筛选）
     *
     * @param username 用户名（模糊查询）
     * @param phone    手机号（模糊查询）
     * @param roleId   角色ID
     * @param status   状态
     * @return 用户列表
     */
    List<SysUser> findList(@Param("username") String username, @Param("phone") String phone,
                           @Param("roleId") Long roleId, @Param("status") Integer status);

    /**
     * 新增用户
     *
     * @param user 用户实体
     * @return 影响行数
     */
    int insert(SysUser user);

    /**
     * 更新用户信息
     *
     * @param user 用户实体
     * @return 影响行数
     */
    int update(SysUser user);

    /**
     * 修改密码
     *
     * @param id       用户ID
     * @param password 新密码
     * @return 影响行数
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 更新头像
     *
     * @param id     用户ID
     * @param avatar 头像URL
     * @return 影响行数
     */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
}
