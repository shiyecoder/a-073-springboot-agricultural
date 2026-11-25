package com.farm.product.controller;

import com.farm.product.entity.StockRecord;
import com.farm.product.service.StockRecordService;
import com.farm.product.util.PageResult;
import com.farm.product.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 出入库记录控制器
 * 提供出入库记录的查询和新增功能，新增记录时同步更新库存
 */
@RestController
@RequestMapping("/api/stock/record")
public class StockRecordController {

    @Resource
    private StockRecordService stockRecordService;

    /**
     * 分页查询出入库记录列表
     * 支持按产品名称、类型、时间范围筛选
     */
    @GetMapping("/list")
    public Result<PageResult<StockRecord>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        try {
            PageHelper.startPage(pageNum, pageSize);
            List<StockRecord> list = stockRecordService.findList(productName, type, startTime, endTime);
            PageInfo<StockRecord> pageInfo = new PageInfo<>(list);

            PageResult<StockRecord> pageResult = new PageResult<>();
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
     * 新增出入库记录
     * 同时更新对应产品的库存数量：入库增加，出库减少
     * 操作人自动取当前登录用户
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody StockRecord record, HttpServletRequest request) {
        try {
            String username = (String) request.getAttribute("username");
            if (username != null && !username.isEmpty()) {
                record.setOperator(username);
            }
            stockRecordService.addRecord(record);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
