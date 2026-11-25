package com.farm.product.mapper;

import com.farm.product.entity.ProductCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 产品分类 Mapper 接口
 */
@Mapper
public interface ProductCategoryMapper {

    /**
     * 分页查询分类列表（支持分类名筛选）
     *
     * @param name 分类名称（模糊查询）
     * @return 分类列表
     */
    List<ProductCategory> findList(@Param("name") String name);

    /**
     * 根据ID查询分类
     *
     * @param id 分类ID
     * @return 分类信息，不存在返回 null
     */
    ProductCategory findById(@Param("id") Long id);

    /**
     * 查询所有分类
     *
     * @return 分类列表
     */
    List<ProductCategory> findAll();

    /**
     * 新增分类
     *
     * @param category 分类实体
     * @return 影响行数
     */
    int insert(ProductCategory category);

    /**
     * 更新分类信息
     *
     * @param category 分类实体
     * @return 影响行数
     */
    int update(ProductCategory category);

    /**
     * 根据ID删除分类
     *
     * @param id 分类ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);

    /**
     * 统计该分类下的产品数量
     *
     * @param categoryId 分类ID
     * @return 产品数量
     */
    int countProducts(@Param("categoryId") Long categoryId);
}
