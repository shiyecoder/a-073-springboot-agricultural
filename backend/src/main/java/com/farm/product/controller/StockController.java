package com.farm.product.controller;

import com.farm.product.entity.Stock;
import com.farm.product.service.StockService;
import com.farm.product.util.PageResult;
import com.farm.product.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 库存管理控制器
 * 提供库存的查询、修改及库存预警功能
 */
@RestController
@RequestMapping("/api/stock")
public class StockController {

    @Resource
    private StockService stockService;

    /**
     * 分页查询库存列表
     * 支持按产品名称、分类ID筛选
     */
    @GetMapping("/list")
    public Result<PageResult<Stock>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) Long categoryId) {
        try {
            PageHelper.startPage(pageNum, pageSize);
            List<Stock> list = stockService.findList(productName, categoryId);
            PageInfo<Stock> pageInfo = new PageInfo<>(list);

            PageResult<Stock> pageResult = new PageResult<>();
            pageResult.setList(pageInfo.getList());
            pageResult.setTotal(pageInfo.getTotal());
            pageResult.setPageNum(pageNum);
            pageResult.setPageSize(pageSize);

            return Result.success(pageResult);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新库存信息
     * 修改库存数量、预警阈值等
     */
    @PostMapping("/update")
    public Result<?> update(@RequestBody Stock stock) {
        try {
            stockService.update(stock);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据产品ID查询库存
     */
    @GetMapping("/product/{productId}")
    public Result<Stock> getByProductId(@PathVariable Long productId) {
        try {
            Stock stock = stockService.findByProductId(productId);
            return Result.success(stock);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询库存预警列表
     * 返回库存数量低于预警阈值的产品
     */
    @GetMapping("/warning")
    public Result<List<Stock>> warning() {
        try {
            List<Stock> list = stockService.getWarningList();
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
