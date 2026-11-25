package com.farm.product.service.impl;

import com.farm.product.entity.Stock;
import com.farm.product.mapper.StockMapper;
import com.farm.product.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 库存服务实现类
 */
@Service
public class StockServiceImpl implements StockService {

    @Autowired
    private StockMapper stockMapper;

    /**
     * 条件查询库存列表
     */
    @Override
    public List<Stock> findList(String productName, Long categoryId) {
        return stockMapper.findList(productName, categoryId);
    }

    /**
     * 根据产品ID查询库存
     */
    @Override
    public Stock findByProductId(Long productId) {
        return stockMapper.findByProductId(productId);
    }

    /**
     * 更新库存数量和预警阈值
     */
    @Override
    public void update(Stock stock) {
        stock.setUpdateTime(new Date());
        stockMapper.update(stock);
    }

    /**
     * 获取库存预警数量（库存数量低于预警阈值的记录数）
     */
    @Override
    public int getWarningCount() {
        return stockMapper.countWarning();
    }

    /**
     * 获取库存预警列表
     */
    @Override
    public List<Stock> getWarningList() {
        return stockMapper.findWarningList();
    }
}
