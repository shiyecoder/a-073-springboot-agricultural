package com.farm.product.service;

import com.farm.product.entity.SysUser;

import java.util.List;

/**
 * 系统用户服务接口
 * 提供用户登录、注册、查询、修改等业务操作
 */
public interface SysUserService {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码（明文）
     * @return 登录成功返回用户信息
     */
    SysUser login(String username, String password);

    /**
     * 用户注册
     * @param sysUser 用户信息（默认角色为普通用户，密码会被加密存储）
     */
    void register(SysUser sysUser);

    /**
     * 根据ID查询用户（包含角色名称）
     * @param id 用户ID
     * @return 用户信息
     */
    SysUser findById(Long id);

    /**
     * 条件查询用户列表
     * @param username 用户名（模糊查询）
     * @param phone 手机号（模糊查询）
     * @param roleId 角色ID
     * @param status 状态
     * @return 用户列表
     */
    List<SysUser> findList(String username, String phone, Long roleId, Integer status);

    /**
     * 新增或修改用户
     * @param sysUser 用户信息（id为空时新增，否则修改）
     */
    void save(SysUser sysUser);

    /**
     * 删除用户
     * @param id 用户ID
     */
    void delete(Long id);

    /**
     * 修改密码
     * @param id 用户ID
     * @param oldPassword 旧密码（明文）
     * @param newPassword 新密码（明文）
     */
    void updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 更新用户头像
     * @param id 用户ID
     * @param avatar 头像路径
     */
    void updateAvatar(Long id, String avatar);

    /**
     * 更新用户个人信息（仅允许修改昵称和手机号）
     * @param sysUser 用户信息
     */
    void updateProfile(SysUser sysUser);
}
