package com.farm.product.service;

import com.farm.product.entity.Stock;

import java.util.List;

/**
 * 库存服务接口
 * 提供库存查询、更新及预警功能
 */
public interface StockService {

    /**
     * 条件查询库存列表
     * @param productName 产品名称（模糊查询）
     * @param categoryId 分类ID
     * @return 库存列表
     */
    List<Stock> findList(String productName, Long categoryId);

    /**
     * 根据产品ID查询库存
     * @param productId 产品ID
     * @return 库存信息
     */
    Stock findByProductId(Long productId);

    /**
     * 更新库存（数量和预警阈值）
     * @param stock 库存信息
     */
    void update(Stock stock);

    /**
     * 获取库存预警数量
     * @return 预警数量
     */
    int getWarningCount();

    /**
     * 获取库存预警列表
     * @return 预警库存列表
     */
    List<Stock> getWarningList();
}
