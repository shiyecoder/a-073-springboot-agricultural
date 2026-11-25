package com.farm.product.service;

import com.farm.product.entity.StockRecord;

import java.util.List;

/**
 * 库存变动记录服务接口
 * 提供出入库记录的查询和新增功能
 */
public interface StockRecordService {

    /**
     * 条件查询库存变动记录
     * @param productName 产品名称（模糊查询）
     * @param type 变动类型：1-入库 2-出库
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 变动记录列表
     */
    List<StockRecord> findList(String productName, Integer type, String startTime, String endTime);

    /**
     * 新增出入库记录并同步更新库存数量
     * 入库：库存数量增加；出库：库存数量减少（库存不足时抛出异常）
     * @param stockRecord 变动记录信息
     */
    void addRecord(StockRecord stockRecord);
}
