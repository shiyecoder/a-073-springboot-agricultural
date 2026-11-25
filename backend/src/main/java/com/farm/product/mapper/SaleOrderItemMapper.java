package com.farm.product.mapper;

import com.farm.product.entity.SaleOrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 销售订单明细 Mapper 接口
 */
@Mapper
public interface SaleOrderItemMapper {

    /**
     * 根据订单ID查询订单明细列表
     *
     * @param orderId 订单ID
     * @return 订单明细列表
     */
    List<SaleOrderItem> findByOrderId(@Param("orderId") Long orderId);

    /**
     * 新增订单明细
     *
     * @param item 订单明细实体
     * @return 影响行数
     */
    int insert(SaleOrderItem item);

    /**
     * 根据订单ID删除该订单所有明细
     *
     * @param orderId 订单ID
     * @return 影响行数
     */
    int deleteByOrderId(@Param("orderId") Long orderId);
}
