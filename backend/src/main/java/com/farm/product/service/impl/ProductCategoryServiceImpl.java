package com.farm.product.service.impl;

import com.farm.product.entity.ProductCategory;
import com.farm.product.mapper.ProductCategoryMapper;
import com.farm.product.service.ProductCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 农产品分类服务实现类
 */
@Service
public class ProductCategoryServiceImpl implements ProductCategoryService {

    @Autowired
    private ProductCategoryMapper productCategoryMapper;

    /**
     * 条件查询分类列表
     */
    @Override
    public List<ProductCategory> findList(String name) {
        return productCategoryMapper.findList(name);
    }

    /**
     * 根据ID查询分类
     */
    @Override
    public ProductCategory findById(Long id) {
        return productCategoryMapper.findById(id);
    }

    /**
     * 查询所有分类
     */
    @Override
    public List<ProductCategory> findAll() {
        return productCategoryMapper.findAll();
    }

    /**
     * 新增或修改分类
     */
    @Override
    public void save(ProductCategory category) {
        if (category.getId() == null) {
            category.setCreateTime(new Date());
            category.setUpdateTime(new Date());
            productCategoryMapper.insert(category);
        } else {
            category.setUpdateTime(new Date());
            productCategoryMapper.update(category);
        }
    }

    /**
     * 删除分类：如果该分类下存在产品则抛出异常，禁止删除
     */
    @Override
    public void delete(Long id) {
        int count = productCategoryMapper.countProducts(id);
        if (count > 0) {
            throw new RuntimeException("该分类下存在产品，无法删除");
        }
        productCategoryMapper.deleteById(id);
    }
}
