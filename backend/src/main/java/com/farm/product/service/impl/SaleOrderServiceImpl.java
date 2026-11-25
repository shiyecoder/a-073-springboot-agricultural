package com.farm.product.service.impl;

import com.farm.product.entity.SaleOrder;
import com.farm.product.entity.SaleOrderItem;
import com.farm.product.entity.Stock;
import com.farm.product.mapper.SaleOrderItemMapper;
import com.farm.product.mapper.SaleOrderMapper;
import com.farm.product.mapper.StockMapper;
import com.farm.product.service.SaleOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class SaleOrderServiceImpl implements SaleOrderService {

    @Autowired
    private SaleOrderMapper saleOrderMapper;

    @Autowired
    private SaleOrderItemMapper saleOrderItemMapper;

    @Autowired
    private StockMapper stockMapper;

    @Override
    public List<SaleOrder> findList(String orderNo, String customerName, Integer status,
                                    String startTime, String endTime) {
        return saleOrderMapper.findList(orderNo, customerName, status, startTime, endTime);
    }

    @Override
    public SaleOrder findById(Long id) {
        SaleOrder order = saleOrderMapper.findById(id);
        if (order != null) {
            List<SaleOrderItem> items = saleOrderItemMapper.findByOrderId(id);
            order.setItems(items);
        }
        return order;
    }

    @Override
    @Transactional
    public void save(SaleOrder saleOrder) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (saleOrder.getItems() != null) {
            for (SaleOrderItem item : saleOrder.getItems()) {
                BigDecimal subtotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                item.setSubtotal(subtotal);
                totalAmount = totalAmount.add(subtotal);
            }
        }
        saleOrder.setTotalAmount(totalAmount);

        if (saleOrder.getId() == null) {
            // 新增订单
            saleOrder.setCreateTime(new Date());
            saleOrder.setUpdateTime(new Date());
            saleOrderMapper.insert(saleOrder);

            if (saleOrder.getStatus() != null && saleOrder.getStatus() == 1) {
                deductStock(saleOrder.getItems());
            }
        } else {
            // 编辑订单：校验旧状态
            SaleOrder oldOrder = saleOrderMapper.findById(saleOrder.getId());
            if (oldOrder == null) {
                throw new RuntimeException("订单不存在");
            }
            if (oldOrder.getStatus() != null && oldOrder.getStatus() >= 1) {
                throw new RuntimeException("该订单已确认，无法编辑");
            }

            saleOrder.setUpdateTime(new Date());
            saleOrderMapper.update(saleOrder);
            saleOrderItemMapper.deleteByOrderId(saleOrder.getId());

            // 待处理 → 已确认，扣减库存
            if (saleOrder.getStatus() != null && saleOrder.getStatus() == 1) {
                deductStock(saleOrder.getItems());
            }
        }

        if (saleOrder.getItems() != null) {
            for (SaleOrderItem item : saleOrder.getItems()) {
                item.setOrderId(saleOrder.getId());
                saleOrderItemMapper.insert(item);
            }
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SaleOrder order = saleOrderMapper.findById(id);
        if (order != null && order.getStatus() != null && order.getStatus() >= 1 && order.getStatus() <= 2) {
            throw new RuntimeException("已确认或已完成的订单无法删除");
        }
        saleOrderItemMapper.deleteByOrderId(id);
        saleOrderMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void cancel(Long id) {
        SaleOrder order = saleOrderMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() == 0) {
            // 待处理直接取消，不需要恢复库存
            order.setStatus(3);
            order.setUpdateTime(new Date());
            saleOrderMapper.update(order);
            return;
        }
        if (order.getStatus() != 1) {
            throw new RuntimeException("当前订单状态不允许取消");
        }
        // 已确认 → 已取消，恢复库存
        List<SaleOrderItem> items = saleOrderItemMapper.findByOrderId(id);
        restoreStock(items);

        order.setStatus(3);
        order.setUpdateTime(new Date());
        saleOrderMapper.update(order);
    }

    @Override
    @Transactional
    public void complete(Long id) {
        SaleOrder order = saleOrderMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (order.getStatus() == null || order.getStatus() != 1) {
            throw new RuntimeException("只有已确认的订单才能完成");
        }
        order.setStatus(2);
        order.setUpdateTime(new Date());
        saleOrderMapper.update(order);
    }

    private void deductStock(List<SaleOrderItem> items) {
        if (items == null) return;
        for (SaleOrderItem item : items) {
            Stock stock = stockMapper.findByProductId(item.getProductId());
            if (stock == null) {
                throw new RuntimeException("商品「" + item.getProductName() + "」库存信息不存在");
            }
            if (stock.getQuantity() < item.getQuantity()) {
                throw new RuntimeException("商品「" + item.getProductName() + "」库存不足，当前库存" + stock.getQuantity());
            }
            stock.setQuantity(stock.getQuantity() - item.getQuantity());
            stock.setUpdateTime(new Date());
            stockMapper.update(stock);
        }
    }

    private void restoreStock(List<SaleOrderItem> items) {
        if (items == null) return;
        for (SaleOrderItem item : items) {
            Stock stock = stockMapper.findByProductId(item.getProductId());
            if (stock != null) {
                stock.setQuantity(stock.getQuantity() + item.getQuantity());
                stock.setUpdateTime(new Date());
                stockMapper.update(stock);
            }
        }
    }
}
