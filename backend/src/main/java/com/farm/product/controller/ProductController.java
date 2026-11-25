package com.farm.product.controller;

import com.farm.product.entity.Product;
import com.farm.product.service.ProductService;
import com.farm.product.util.PageResult;
import com.farm.product.util.Result;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 农产品管理控制器
 * 提供农产品的增删改查及分页查询功能
 */
@RestController
@RequestMapping("/api/product")
public class ProductController {

    @Resource
    private ProductService productService;

    /**
     * 分页查询农产品列表
     * 支持按名称、分类、产地、状态筛选
     */
    @GetMapping("/list")
    public Result<PageResult<Product>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) Integer status) {
        try {
            PageHelper.startPage(pageNum, pageSize);
            List<Product> list = productService.findList(name, categoryId, origin, status);
            PageInfo<Product> pageInfo = new PageInfo<>(list);

            PageResult<Product> pageResult = new PageResult<>();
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
     * 根据ID查询农产品详情
     */
    @GetMapping("/{id}")
    public Result<Product> getById(@PathVariable Long id) {
        try {
            Product product = productService.findById(id);
            return Result.success(product);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询所有农产品（用于下拉选择框）
     */
    @GetMapping("/all")
    public Result<List<Product>> all() {
        try {
            List<Product> list = productService.findAll();
            return Result.success(list);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存农产品（新增或修改）
     * id为空时新增，不为空时修改
     */
    @PostMapping("/save")
    public Result<?> save(@RequestBody Product product) {
        try {
            productService.save(product);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除农产品
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            productService.delete(id);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
