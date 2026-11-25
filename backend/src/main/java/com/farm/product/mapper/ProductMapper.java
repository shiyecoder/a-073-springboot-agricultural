package com.farm.product.mapper;

import com.farm.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 农产品 Mapper 接口
 */
@Mapper
public interface ProductMapper {

    /**
     * 分页查询产品列表（支持多条件筛选）
     *
     * @param name       产品名称（模糊查询）
     * @param categoryId 分类ID
     * @param origin     产地（模糊查询）
     * @param status     状态
     * @return 产品列表
     */
    List<Product> findList(@Param("name") String name, @Param("categoryId") Long categoryId,
                           @Param("origin") String origin, @Param("status") Integer status);

    /**
     * 根据ID查询产品
     *
     * @param id 产品ID
     * @return 产品信息，不存在返回 null
     */
    Product findById(@Param("id") Long id);

    /**
     * 查询所有产品
     *
     * @return 产品列表
     */
    List<Product> findAll();

    /**
     * 新增产品
     *
     * @param product 产品实体
     * @return 影响行数
     */
    int insert(Product product);

    /**
     * 更新产品信息
     *
     * @param product 产品实体
     * @return 影响行数
     */
    int update(Product product);

    /**
     * 根据ID删除产品
     *
     * @param id 产品ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);

    /**
     * 统计指定分类下的产品数量
     *
     * @param categoryId 分类ID
     * @return 产品数量
     */
    int countByCategory(@Param("categoryId") Long categoryId);

    /**
     * 统计产品总数
     *
     * @return 产品总数
     */
    int countAll();
}
