package com.farm.product.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 农产品实体类
 */
@Data
public class Product {

    /** 产品ID */
    private Long id;

    /** 产品名称 */
    private String name;

    /** 产品图片 */
    private String image;

    /** 分类ID */
    private Long categoryId;

    /** 产地 */
    private String origin;

    /** 价格 */
    private BigDecimal price;

    /** 计量单位 */
    private String unit;

    /** 产品描述 */
    private String description;

    /** 状态：0-下架 1-上架 */
    private Integer status;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 分类名称（非数据库字段，用于前端展示，由mapper XML关联查询填充） */
    private String categoryName;
}
