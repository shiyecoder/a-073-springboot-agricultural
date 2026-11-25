package com.farm.product.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 库存变动记录实体类
 */
@Data
public class StockRecord {

    /** 记录ID */
    private Long id;

    /** 产品ID */
    private Long productId;

    /** 变动类型：1-入库 2-出库 */
    private Integer type;

    /** 变动数量 */
    private Integer quantity;

    /** 操作人 */
    private String operator;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 产品名称（非数据库字段，用于前端展示，由mapper XML关联查询填充） */
    private String productName;
}
