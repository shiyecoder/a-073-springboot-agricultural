package com.farm.product.controller;

import com.farm.product.entity.SaleOrder;
import com.farm.product.service.SaleOrderService;
import com.farm.product.util.PageResult;
import com.farm.product.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 销售订单管理控制器
 * 提供订单的增删改查及分页查询功能，包含订单明细的处理
 */
@RestController
@RequestMapping("/api/sale/order")
public class SaleOrderController {

    @Resource
    private SaleOrderService orderService;

    /**
     * 分页查询订单列表
     * 支持按订单号、客户名称、状态、时间范围筛选
     */
    @GetMapping("/list")
    public Result<PageResult<SaleOrder>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        try {
            PageHelper.startPage(pageNum, pageSize);
            List<SaleOrder> list = orderService.findList(orderNo, customerName, status, startTime, endTime);
            PageInfo<SaleOrder> pageInfo = new PageInfo<>(list);

            PageResult<SaleOrder> pageResult = new PageResult<>();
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
     * 根据ID查询订单详情（包含订单明细）
     */
    @GetMapping("/{id}")
    public Result<SaleOrder> getById(@PathVariable Long id) {
        try {
            SaleOrder order = orderService.findById(id);
            return Result.success(order);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存订单（新增或修改）
     * 包含订单明细的保存，修改时先删除旧明细再插入新明细
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody SaleOrder order) {
        try {
            orderService.save(order);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除订单
     * 同时删除订单关联的明细记录
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            orderService.delete(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消订单
     * 已确认的订单取消时恢复库存
     */
    @PutMapping("/cancel/{id}")
    public Result<?> cancel(@PathVariable Long id) {
        try {
            orderService.cancel(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 完成订单
     * 仅已确认的订单可标记为已完成
     */
    @PutMapping("/complete/{id}")
    public Result<?> complete(@PathVariable Long id) {
        try {
            orderService.complete(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
