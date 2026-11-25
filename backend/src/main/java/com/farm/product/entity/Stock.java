package com.farm.product.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 库存实体类
 */
@Data
public class Stock {

    /** 库存ID */
    private Long id;

    /** 产品ID */
    private Long productId;

    /** 库存数量 */
    private Integer quantity;

    /** 计量单位 */
    private String unit;

    /** 库存预警阈值 */
    private Integer warningThreshold;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 产品名称（非数据库字段，用于前端展示，由mapper XML关联查询填充） */
    private String productName;

    /** 产品图片（非数据库字段，用于前端展示，由mapper XML关联查询填充） */
    private String productImage;

    /** 分类名称（非数据库字段，用于前端展示，由mapper XML关联查询填充） */
    private String categoryName;
}
