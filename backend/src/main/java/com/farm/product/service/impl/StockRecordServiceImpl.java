package com.farm.product.service.impl;

import com.farm.product.entity.Stock;
import com.farm.product.entity.StockRecord;
import com.farm.product.mapper.StockMapper;
import com.farm.product.mapper.StockRecordMapper;
import com.farm.product.service.StockRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 库存变动记录服务实现类
 */
@Service
public class StockRecordServiceImpl implements StockRecordService {

    @Autowired
    private StockRecordMapper stockRecordMapper;

    @Autowired
    private StockMapper stockMapper;

    /**
     * 条件查询库存变动记录
     */
    @Override
    public List<StockRecord> findList(String productName, Integer type, String startTime, String endTime) {
        return stockRecordMapper.findList(productName, type, startTime, endTime);
    }

    /**
     * 新增出入库记录并同步更新库存
     * type=1 入库：库存数量增加
     * type=2 出库：库存数量减少，库存不足时抛出异常
     */
    @Override
    @Transactional
    public void addRecord(StockRecord stockRecord) {
        Stock stock = stockMapper.findByProductId(stockRecord.getProductId());
        if (stock == null) {
            throw new RuntimeException("该产品库存信息不存在");
        }

        if (stockRecord.getType() == 1) {
            stock.setQuantity(stock.getQuantity() + stockRecord.getQuantity());
        } else if (stockRecord.getType() == 2) {
            if (stock.getQuantity() < stockRecord.getQuantity()) {
                throw new RuntimeException("库存不足，当前库存为" + stock.getQuantity());
            }
            stock.setQuantity(stock.getQuantity() - stockRecord.getQuantity());
        }

        stock.setUpdateTime(new Date());
        stockMapper.update(stock);

        stockRecord.setCreateTime(new Date());
        stockRecordMapper.insert(stockRecord);
    }
}
