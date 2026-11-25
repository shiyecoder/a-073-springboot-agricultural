package com.farm.product.mapper;

import com.farm.product.entity.StockRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 库存变动记录 Mapper 接口
 */
@Mapper
public interface StockRecordMapper {

    /**
     * 分页查询库存变动记录（支持多条件筛选）
     *
     * @param productName 产品名称（模糊查询）
     * @param type        变动类型
     * @param startTime   开始时间
     * @param endTime     结束时间
     * @return 库存变动记录列表
     */
    List<StockRecord> findList(@Param("productName") String productName, @Param("type") Integer type,
                               @Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 新增库存变动记录
     *
     * @param record 库存变动记录实体
     * @return 影响行数
     */
    int insert(StockRecord record);

    /**
     * 按日期范围统计库存变动
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 统计结果列表（如日期、数量等）
     */
    List<Map<String, Object>> countByDateRange(@Param("startDate") String startDate,
                                                @Param("endDate") String endDate);
}
