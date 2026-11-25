package com.farm.product.service;

import com.farm.product.entity.ProductCategory;

import java.util.List;

/**
 * 农产品分类服务接口
 * 提供分类的增删改查功能
 */
public interface ProductCategoryService {

    /**
     * 条件查询分类列表
     * @param name 分类名称（模糊查询）
     * @return 分类列表
     */
    List<ProductCategory> findList(String name);

    /**
     * 根据ID查询分类
     * @param id 分类ID
     * @return 分类信息
     */
    ProductCategory findById(Long id);

    /**
     * 查询所有分类（用于下拉选择）
     * @return 分类列表
     */
    List<ProductCategory> findAll();

    /**
     * 新增或修改分类
     * @param category 分类信息
     */
    void save(ProductCategory category);

    /**
     * 删除分类（如果分类下存在产品则不允许删除）
     * @param id 分类ID
     */
    void delete(Long id);
}
