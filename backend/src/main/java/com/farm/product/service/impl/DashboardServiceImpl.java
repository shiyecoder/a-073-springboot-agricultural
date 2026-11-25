package com.farm.product.service.impl;

import com.farm.product.entity.ProductCategory;
import com.farm.product.entity.Stock;
import com.farm.product.mapper.*;
import com.farm.product.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 仪表盘服务实现类
 * 聚合各模块数据，为首页提供统计信息
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private ProductCategoryMapper productCategoryMapper;

    @Autowired
    private SaleOrderMapper saleOrderMapper;

    @Autowired
    private StockMapper stockMapper;

    @Autowired
    private StockRecordMapper stockRecordMapper;

    /**
     * 获取各分类的产品数量统计：遍历所有分类，统计每个分类下的产品数
     */
    @Override
    public List<Map<String, Object>> getCategoryStats() {
        List<ProductCategory> categories = productCategoryMapper.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (ProductCategory category : categories) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", category.getName());
            map.put("value", productMapper.countByCategory(category.getId()));
            result.add(map);
        }
        return result;
    }

    /**
     * 获取库存预警列表
     */
    @Override
    public List<Stock> getStockWarningList() {
        return stockMapper.findWarningList();
    }

    /**
     * 获取近7天的销售趋势数据
     */
    @Override
    public List<Map<String, Object>> getSalesTrend7Days() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -6);
        String startDate = sdf.format(calendar.getTime());
        String endDate = sdf.format(new Date());
        return saleOrderMapper.salesByDate(startDate, endDate);
    }

    /**
     * 获取近6个月的销售趋势数据
     */
    @Override
    public List<Map<String, Object>> getSalesTrendMonthly() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MONTH, -5);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        String startDate = sdf.format(calendar.getTime());
        String endDate = sdf.format(new Date());
        return saleOrderMapper.salesByMonth(startDate, endDate);
    }

    /**
     * 获取销售额Top5的产品
     */
    @Override
    public List<Map<String, Object>> getTopProducts() {
        return saleOrderMapper.topProducts(5);
    }

    /**
     * 获取近7天的出入库统计数据
     */
    @Override
    public List<Map<String, Object>> getStockRecordStats() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -6);
        String startDate = sdf.format(calendar.getTime());
        String endDate = sdf.format(new Date());
        return stockRecordMapper.countByDateRange(startDate, endDate);
    }

    /**
     * 获取首页汇总数据：产品总数、订单总数、销售总额、库存预警数
     */
    @Override
    public Map<String, Object> getSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("productCount", productMapper.countAll());
        summary.put("orderCount", saleOrderMapper.countAll());
        BigDecimal totalSales = saleOrderMapper.sumTotalAmount();
        summary.put("totalSales", totalSales != null ? totalSales : BigDecimal.ZERO);
        summary.put("warningCount", stockMapper.countWarning());
        return summary;
    }
}
