package com.farm.product.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页查询结果封装类
 * <p>
 * 用于封装分页查询的返回数据，包含数据列表和分页信息。
 * 前端分页组件（如Element的el-pagination）需要总记录数来计算总页数。
 * </p>
 * <p>
 * 使用示例：
 * PageResult<Product> pageResult = new PageResult<>(productList, total, pageNum, pageSize);
 * return Result.success(pageResult);
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    /**
     * 当前页数据列表
     */
    private List<T> list;

    /**
     * 总记录数（用于前端分页组件计算总页数）
     */
    private Long total;

    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 每页显示条数
     */
    private Integer pageSize;

}
