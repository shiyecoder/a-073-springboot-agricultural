package com.farm.product.controller;

import com.farm.product.entity.Stock;
import com.farm.product.service.DashboardService;
import com.farm.product.util.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘控制器
 * 提供首页数据统计和图表数据接口
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Resource
    private DashboardService dashboardService;

    /**
     * 获取首页汇总数据
     * 包括产品总数、订单总数、销售总额、库存预警数量
     */
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        try {
            Map<String, Object> data = dashboardService.getSummary();
            return Result.success(data);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取产品分类统计数据（饼图）
     * 统计每个分类下的产品数量
     */
    @GetMapping("/categoryStats")
    public Result<List<Map<String, Object>>> categoryStats() {
        try {
            List<Map<String, Object>> list = dashboardService.getCategoryStats();
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取库存预警数据（柱状图）
     * 返回库存数量低于预警阈值的产品列表
     */
    @GetMapping("/stockWarning")
    public Result<List<Stock>> stockWarning() {
        try {
            List<Stock> list = dashboardService.getStockWarningList();
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取近7天销售趋势数据（折线图）
     * 按天统计销售金额
     */
    @GetMapping("/salesTrend")
    public Result<List<Map<String, Object>>> salesTrend() {
        try {
            List<Map<String, Object>> list = dashboardService.getSalesTrend7Days();
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取近6个月销售趋势数据（折线图）
     * 按月统计销售金额
     */
    @GetMapping("/salesMonthly")
    public Result<List<Map<String, Object>>> salesMonthly() {
        try {
            List<Map<String, Object>> list = dashboardService.getSalesTrendMonthly();
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取销量TOP5产品数据（排行榜）
     */
    @GetMapping("/topProducts")
    public Result<List<Map<String, Object>>> topProducts() {
        try {
            List<Map<String, Object>> list = dashboardService.getTopProducts();
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取出入库统计数据
     * 按日期统计入库和出库数量
     */
    @GetMapping("/stockRecordStats")
    public Result<List<Map<String, Object>>> stockRecordStats() {
        try {
            List<Map<String, Object>> list = dashboardService.getStockRecordStats();
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
