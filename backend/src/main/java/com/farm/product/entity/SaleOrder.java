package com.farm.product.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 销售订单实体类
 */
@Data
public class SaleOrder {

    /** 订单ID */
    private Long id;

    /** 订单编号 */
    private String orderNo;

    /** 客户名称 */
    private String customerName;

    /** 订单总金额 */
    private BigDecimal totalAmount;

    /** 订单状态：0-待处理 1-已确认 2-已完成 3-已取消 */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 订单明细列表（非数据库字段，用于前端展示，由mapper XML或业务层填充） */
    private List<SaleOrderItem> items;
}
