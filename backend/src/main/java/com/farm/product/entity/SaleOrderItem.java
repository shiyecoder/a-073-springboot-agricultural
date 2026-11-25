package com.farm.product.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 销售订单明细实体类
 */
@Data
public class SaleOrderItem {

    /** 明细ID */
    private Long id;

    /** 订单ID */
    private Long orderId;

    /** 产品ID */
    private Long productId;

    /** 产品名称 */
    private String productName;

    /** 单价 */
    private BigDecimal price;

    /** 数量 */
    private Integer quantity;

    /** 小计金额 */
    private BigDecimal subtotal;
}
