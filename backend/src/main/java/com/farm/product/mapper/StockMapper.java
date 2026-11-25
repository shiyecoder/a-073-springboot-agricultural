package com.farm.product.mapper;

import com.farm.product.entity.Stock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 库存 Mapper 接口
 */
@Mapper
public interface StockMapper {

    /**
     * 分页查询库存列表（支持产品名、分类筛选）
     *
     * @param productName 产品名称（模糊查询）
     * @param categoryId  分类ID
     * @return 库存列表
     */
    List<Stock> findList(@Param("productName") String productName, @Param("categoryId") Long categoryId);

    /**
     * 根据产品ID查询库存
     *
     * @param productId 产品ID
     * @return 库存信息，不存在返回 null
     */
    Stock findByProductId(@Param("productId") Long productId);

    /**
     * 新增库存记录
     *
     * @param stock 库存实体
     * @return 影响行数
     */
    int insert(Stock stock);

    /**
     * 更新库存信息
     *
     * @param stock 库存实体
     * @return 影响行数
     */
    int update(Stock stock);

    /**
     * 统计库存预警数量（库存数量小于预警阈值的记录数）
     *
     * @return 预警数量
     */
    int countWarning();

    /**
     * 查询库存预警列表（库存数量小于预警阈值的记录）
     *
     * @return 预警库存列表
     */
    List<Stock> findWarningList();

    /**
     * 根据产品ID删除库存记录
     *
     * @param productId 产品ID
     * @return 影响行数
     */
    int deleteByProductId(@Param("productId") Long productId);
}
