import request from '@/utils/request'

/**
 * 仪表盘/首页统计相关接口
 */

/** 获取概览统计数据（产品数、订单数、销售额等） */
export function getSummary() {
  return request({
    url: '/api/dashboard/summary',
    method: 'get'
  })
}

/** 获取分类统计数据 */
export function getCategoryStats() {
  return request({
    url: '/api/dashboard/categoryStats',
    method: 'get'
  })
}

/** 获取库存预警数据 */
export function getStockWarning() {
  return request({
    url: '/api/dashboard/stockWarning',
    method: 'get'
  })
}

/** 获取销售趋势数据（折线图） */
export function getSalesTrend() {
  return request({
    url: '/api/dashboard/salesTrend',
    method: 'get'
  })
}

/** 获取月度销售数据（柱状图） */
export function getSalesMonthly() {
  return request({
    url: '/api/dashboard/salesMonthly',
    method: 'get'
  })
}

/** 获取热销产品排行 */
export function getTopProducts() {
  return request({
    url: '/api/dashboard/topProducts',
    method: 'get'
  })
}

/** 获取出入库记录统计 */
export function getStockRecordStats() {
  return request({
    url: '/api/dashboard/stockRecordStats',
    method: 'get'
  })
}
