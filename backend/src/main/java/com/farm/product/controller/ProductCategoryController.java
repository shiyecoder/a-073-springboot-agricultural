package com.farm.product.controller;

import com.farm.product.entity.ProductCategory;
import com.farm.product.service.ProductCategoryService;
import com.farm.product.util.PageResult;
import com.farm.product.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 农产品分类管理控制器
 * 提供分类的增删改查及分页查询功能
 */
@RestController
@RequestMapping("/api/product/category")
public class ProductCategoryController {

    @Resource
    private ProductCategoryService categoryService;

    /**
     * 分页查询分类列表
     * 支持按分类名称筛选
     */
    @GetMapping("/list")
    public Result<PageResult<ProductCategory>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name) {
        try {
            PageHelper.startPage(pageNum, pageSize);
            List<ProductCategory> list = categoryService.findList(name);
            PageInfo<ProductCategory> pageInfo = new PageInfo<>(list);

            PageResult<ProductCategory> pageResult = new PageResult<>();
            pageResult.setList(pageInfo.getList());
            pageResult.setTotal(pageInfo.getTotal());
            pageResult.setPageNum(pageNum);
            pageResult.setPageSize(pageSize);

            return Result.success(pageResult);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询分类详情
     */
    @GetMapping("/{id}")
    public Result<ProductCategory> getById(@PathVariable Long id) {
        try {
            ProductCategory category = categoryService.findById(id);
            return Result.success(category);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询所有分类（用于下拉选择框）
     */
    @GetMapping("/all")
    public Result<List<ProductCategory>> all() {
        try {
            List<ProductCategory> list = categoryService.findAll();
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存分类（新增或修改）
     * id为空时新增，不为空时修改
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody ProductCategory category) {
        try {
            categoryService.save(category);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除分类
     * 如果分类下有产品则不允许删除
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            categoryService.delete(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
