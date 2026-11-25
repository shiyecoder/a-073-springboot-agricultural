package com.farm.product.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 系统菜单实体类
 */
@Data
public class SysMenu {

    /** 菜单ID */
    private Long id;

    /** 父菜单ID */
    private Long parentId;

    /** 菜单名称 */
    private String menuName;

    /** 路由路径 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 菜单图标 */
    private String icon;

    /** 排序号 */
    private Integer sortOrder;

    /** 菜单类型：1-目录 2-菜单 3-按钮 */
    private Integer menuType;

    /** 状态：0-禁用 1-正常 */
    private Integer status;

    /** 是否可见：0-隐藏 1-显示 */
    private Integer visible;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 子菜单列表（非数据库字段，用于树形结构展示，由mapper XML或业务层填充） */
    private List<SysMenu> children;
}
