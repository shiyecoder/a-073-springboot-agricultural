package com.farm.product.mapper;

import com.farm.product.entity.SaleOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 销售订单 Mapper 接口
 */
@Mapper
public interface SaleOrderMapper {

    /**
     * 分页查询订单列表（支持多条件筛选）
     *
     * @param orderNo     订单编号（模糊查询）
     * @param customerName 客户名称（模糊查询）
     * @param status      订单状态
     * @param startTime   开始时间
     * @param endTime     结束时间
     * @return 订单列表
     */
    List<SaleOrder> findList(@Param("orderNo") String orderNo, @Param("customerName") String customerName,
                             @Param("status") Integer status, @Param("startTime") String startTime,
                             @Param("endTime") String endTime);

    /**
     * 根据ID查询订单
     *
     * @param id 订单ID
     * @return 订单信息，不存在返回 null
     */
    SaleOrder findById(@Param("id") Long id);

    /**
     * 新增订单
     *
     * @param order 订单实体
     * @return 影响行数
     */
    int insert(SaleOrder order);

    /**
     * 更新订单信息
     *
     * @param order 订单实体
     * @return 影响行数
     */
    int update(SaleOrder order);

    /**
     * 根据ID删除订单
     *
     * @param id 订单ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);

    /**
     * 统计订单总数
     *
     * @return 订单总数
     */
    int countAll();

    /**
     * 统计订单总金额
     *
     * @return 总金额，无数据返回 null
     */
    BigDecimal sumTotalAmount();

    /**
     * 按日期统计销售额
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 统计结果列表（如日期、金额等）
     */
    List<Map<String, Object>> salesByDate(@Param("startDate") String startDate,
                                           @Param("endDate") String endDate);

    /**
     * 按月统计销售额
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 统计结果列表（如月份、金额等）
     */
    List<Map<String, Object>> salesByMonth(@Param("startDate") String startDate,
                                            @Param("endDate") String endDate);

    /**
     * 查询销量前N的产品
     *
     * @param limit 数量限制
     * @return 统计结果列表（如产品名、销量等）
     */
    List<Map<String, Object>> topProducts(@Param("limit") int limit);
}
