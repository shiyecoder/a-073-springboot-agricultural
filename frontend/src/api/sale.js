import request from '@/utils/request'

/**
 * 销售管理相关接口
 */

/** 获取订单列表（分页） */
export function getOrderList(params) {
  return request({
    url: '/api/sale/order/list',
    method: 'get',
    params
  })
}

/** 根据 ID 获取订单详情 */
export function getOrderById(id) {
  return request({
    url: `/api/sale/order/${id}`,
    method: 'get'
  })
}

/** 新增或编辑订单 */
export function saveOrder(data) {
  return request({
    url: '/api/sale/order/save',
    method: 'post',
    data
  })
}

/** 删除订单 */
export function deleteOrder(id) {
  return request({
    url: `/api/sale/order/${id}`,
    method: 'delete'
  })
}

/** 取消订单 */
export function cancelOrder(id) {
  return request({
    url: `/api/sale/order/cancel/${id}`,
    method: 'put'
  })
}

/** 完成订单 */
export function completeOrder(id) {
  return request({
    url: `/api/sale/order/complete/${id}`,
    method: 'put'
  })
}
