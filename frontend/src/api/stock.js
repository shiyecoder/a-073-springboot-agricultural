import request from '@/utils/request'

/**
 * 库存管理相关接口
 * 包含库存查询、库存更新、预警和出入库记录
 */

// ==================== 库存管理 ====================

/** 获取库存列表（分页） */
export function getStockList(params) {
  return request({
    url: '/api/stock/list',
    method: 'get',
    params
  })
}

/** 更新库存信息 */
export function updateStock(data) {
  return request({
    url: '/api/stock/update',
    method: 'post',
    data
  })
}

/** 获取库存预警列表 */
export function getWarningList() {
  return request({
    url: '/api/stock/warning',
    method: 'get'
  })
}

/** 根据产品ID查询库存 */
export function getStockByProductId(productId) {
  return request({
    url: `/api/stock/product/${productId}`,
    method: 'get'
  })
}

// ==================== 出入库记录 ====================

/** 获取出入库记录列表（分页） */
export function getStockRecordList(params) {
  return request({
    url: '/api/stock/record/list',
    method: 'get',
    params
  })
}

/** 新增出入库记录 */
export function saveStockRecord(data) {
  return request({
    url: '/api/stock/record/save',
    method: 'post',
    data
  })
}
