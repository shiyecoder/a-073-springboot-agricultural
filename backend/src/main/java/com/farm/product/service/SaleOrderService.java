package com.farm.product.service;

import com.farm.product.entity.SaleOrder;

import java.util.List;

/**
 * 销售订单服务接口
 * 提供订单的增删改查功能
 */
public interface SaleOrderService {

    /**
     * 条件查询订单列表
     * @param orderNo 订单编号（模糊查询）
     * @param customerName 客户名称（模糊查询）
     * @param status 订单状态
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单列表
     */
    List<SaleOrder> findList(String orderNo, String customerName, Integer status, String startTime, String endTime);

    /**
     * 根据ID查询订单（包含订单明细）
     * @param id 订单ID
     * @return 订单信息（含明细列表）
     */
    SaleOrder findById(Long id);

    /**
     * 新增或修改订单（含订单明细）
     * 自动根据明细计算订单总金额
     * @param saleOrder 订单信息（含明细列表）
     */
    void save(SaleOrder saleOrder);

    /**
     * 删除订单及其明细
     * @param id 订单ID
     */
    void delete(Long id);

    /**
     * 取消订单，恢复库存
     * 仅已确认(1)状态的订单可取消
     * @param id 订单ID
     */
    void cancel(Long id);

    /**
     * 完成订单
     * 仅已确认(1)状态的订单可完成
     * @param id 订单ID
     */
    void complete(Long id);
}
