package com.farm.product.service;

import com.farm.product.entity.Stock;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘服务接口
 * 提供首页统计数据、图表数据等功能
 */
public interface DashboardService {

    /**
     * 获取各分类的产品数量统计
     * @return 分类名称和对应产品数量
     */
    List<Map<String, Object>> getCategoryStats();

    /**
     * 获取库存预警列表
     * @return 预警库存列表
     */
    List<Stock> getStockWarningList();

    /**
     * 获取近7天的销售趋势数据
     * @return 日期和销售金额
     */
    List<Map<String, Object>> getSalesTrend7Days();

    /**
     * 获取近6个月的销售趋势数据
     * @return 月份和销售金额
     */
    List<Map<String, Object>> getSalesTrendMonthly();

    /**
     * 获取销售额Top5的产品
     * @return 产品名称和销售金额
     */
    List<Map<String, Object>> getTopProducts();

    /**
     * 获取近7天的出入库统计数据
     * @return 日期及入库/出库数量
     */
    List<Map<String, Object>> getStockRecordStats();

    /**
     * 获取首页汇总数据
     * @return 包含 productCount、orderCount、totalSales、warningCount
     */
    Map<String, Object> getSummary();
}
