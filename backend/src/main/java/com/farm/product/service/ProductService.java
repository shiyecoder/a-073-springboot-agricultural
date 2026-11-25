package com.farm.product.service;

import com.farm.product.entity.Product;

import java.util.List;

/**
 * 农产品服务接口
 * 提供产品的增删改查功能
 */
public interface ProductService {

    /**
     * 条件查询产品列表
     * @param name 产品名称（模糊查询）
     * @param categoryId 分类ID
     * @param origin 产地（模糊查询）
     * @param status 状态
     * @return 产品列表
     */
    List<Product> findList(String name, Long categoryId, String origin, Integer status);

    /**
     * 根据ID查询产品
     * @param id 产品ID
     * @return 产品信息
     */
    Product findById(Long id);

    /**
     * 查询所有产品（用于下拉选择）
     * @return 产品列表
     */
    List<Product> findAll();

    /**
     * 新增或修改产品（新增时同时创建默认库存记录）
     * @param product 产品信息
     */
    void save(Product product);

    /**
     * 删除产品（同时删除关联的库存记录）
     * @param id 产品ID
     */
    void delete(Long id);
}
