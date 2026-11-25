import request from '@/utils/request'

/**
 * 农产品管理相关接口
 * 包含分类管理和产品管理
 */

// ==================== 分类管理 ====================

/** 获取分类列表（分页） */
export function getCategoryList(params) {
  return request({
    url: '/api/product/category/list',
    method: 'get',
    params
  })
}

/** 根据 ID 获取分类详情 */
export function getCategoryById(id) {
  return request({
    url: `/api/product/category/${id}`,
    method: 'get'
  })
}

/** 获取所有分类（不分页，用于下拉选择） */
export function getAllCategories() {
  return request({
    url: '/api/product/category/all',
    method: 'get'
  })
}

/** 新增或编辑分类 */
export function saveCategory(data) {
  return request({
    url: '/api/product/category/save',
    method: 'post',
    data
  })
}

/** 删除分类 */
export function deleteCategory(id) {
  return request({
    url: `/api/product/category/${id}`,
    method: 'delete'
  })
}

// ==================== 产品管理 ====================

/** 获取产品列表（分页） */
export function getProductList(params) {
  return request({
    url: '/api/product/list',
    method: 'get',
    params
  })
}

/** 根据 ID 获取产品详情 */
export function getProductById(id) {
  return request({
    url: `/api/product/${id}`,
    method: 'get'
  })
}

/** 获取所有产品（不分页） */
export function getAllProducts() {
  return request({
    url: '/api/product/all',
    method: 'get'
  })
}

/** 新增或编辑产品 */
export function saveProduct(data) {
  return request({
    url: '/api/product/save',
    method: 'post',
    data
  })
}

/** 删除产品 */
export function deleteProduct(id) {
  return request({
    url: `/api/product/${id}`,
    method: 'delete'
  })
}
