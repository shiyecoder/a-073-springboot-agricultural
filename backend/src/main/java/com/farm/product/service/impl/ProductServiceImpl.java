package com.farm.product.service.impl;

import com.farm.product.entity.Product;
import com.farm.product.entity.Stock;
import com.farm.product.mapper.ProductMapper;
import com.farm.product.mapper.StockMapper;
import com.farm.product.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 农产品服务实现类
 */
@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private StockMapper stockMapper;

    /**
     * 条件查询产品列表
     */
    @Override
    public List<Product> findList(String name, Long categoryId, String origin, Integer status) {
        return productMapper.findList(name, categoryId, origin, status);
    }

    /**
     * 根据ID查询产品
     */
    @Override
    public Product findById(Long id) {
        return productMapper.findById(id);
    }

    /**
     * 查询所有产品
     */
    @Override
    public List<Product> findAll() {
        return productMapper.findAll();
    }

    /**
     * 新增或修改产品：新增时自动创建一条默认库存记录
     */
    @Override
    @Transactional
    public void save(Product product) {
        if (product.getId() == null) {
            product.setCreateTime(new Date());
            product.setUpdateTime(new Date());
            productMapper.insert(product);
            Stock stock = new Stock();
            stock.setProductId(product.getId());
            stock.setQuantity(0);
            stock.setUnit(product.getUnit());
            stock.setWarningThreshold(10);
            stock.setUpdateTime(new Date());
            stockMapper.insert(stock);
        } else {
            product.setUpdateTime(new Date());
            productMapper.update(product);
        }
    }

    /**
     * 删除产品及其关联的库存记录
     */
    @Override
    @Transactional
    public void delete(Long id) {
        stockMapper.deleteByProductId(id);
        productMapper.deleteById(id);
    }
}
