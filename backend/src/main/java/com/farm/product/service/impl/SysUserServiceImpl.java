package com.farm.product.service.impl;

import com.farm.product.entity.SysUser;
import com.farm.product.mapper.SysUserMapper;
import com.farm.product.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 系统用户服务实现类
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    /**
     * 用户登录：校验用户名、密码和账号状态
     */
    @Override
    public SysUser login(String username, String password) {
        SysUser user = sysUserMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名不存在");
        }
        if (!bCryptPasswordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("该账号已被禁用，请联系管理员");
        }
        user.setPassword(null);
        return user;
    }

    /**
     * 用户注册：默认角色为普通用户（role_id=2），密码加密存储
     */
    @Override
    public void register(SysUser sysUser) {
        SysUser existUser = sysUserMapper.findByUsername(sysUser.getUsername());
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        sysUser.setPassword(bCryptPasswordEncoder.encode(sysUser.getPassword()));
        sysUser.setRoleId(2L);
        sysUser.setStatus(1);
        sysUser.setCreateTime(new Date());
        sysUser.setUpdateTime(new Date());
        sysUserMapper.insert(sysUser);
    }

    /**
     * 根据ID查询用户信息（包含角色名称）
     */
    @Override
    public SysUser findById(Long id) {
        return sysUserMapper.findById(id);
    }

    /**
     * 条件查询用户列表
     */
    @Override
    public List<SysUser> findList(String username, String phone, Long roleId, Integer status) {
        return sysUserMapper.findList(username, phone, roleId, status);
    }

    /**
     * 新增或修改用户：根据id是否为空判断操作类型
     */
    @Override
    public void save(SysUser sysUser) {
        if (sysUser.getId() == null) {
            SysUser existUser = sysUserMapper.findByUsername(sysUser.getUsername());
            if (existUser != null) {
                throw new RuntimeException("用户名已存在");
            }
            sysUser.setPassword(bCryptPasswordEncoder.encode(sysUser.getPassword()));
            sysUser.setCreateTime(new Date());
            sysUser.setUpdateTime(new Date());
            sysUserMapper.insert(sysUser);
        } else {
            sysUser.setUpdateTime(new Date());
            sysUserMapper.update(sysUser);
        }
    }

    /**
     * 删除用户
     */
    @Override
    public void delete(Long id) {
        sysUserMapper.deleteById(id);
    }

    /**
     * 修改密码：先验证旧密码是否正确
     */
    @Override
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.findById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!bCryptPasswordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码错误");
        }
        String encodedPassword = bCryptPasswordEncoder.encode(newPassword);
        sysUserMapper.updatePassword(id, encodedPassword);
    }

    /**
     * 更新用户头像路径
     */
    @Override
    public void updateAvatar(Long id, String avatar) {
        sysUserMapper.updateAvatar(id, avatar);
    }

    /**
     * 更新个人信息：仅更新昵称和手机号
     */
    @Override
    public void updateProfile(SysUser sysUser) {
        SysUser updateUser = new SysUser();
        updateUser.setId(sysUser.getId());
        updateUser.setNickname(sysUser.getNickname());
        updateUser.setPhone(sysUser.getPhone());
        updateUser.setUpdateTime(new Date());
        sysUserMapper.update(updateUser);
    }
}
