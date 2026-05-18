import request from '@/utils/request'

// 查询订单列表
export function queryOrderList(data) {
  return request({
    url: '/order/query',
    method: 'post',
    data
  })
}

// 根据ID查询订单
export function getOrderById(id) {
  return request({
    url: `/order/getById`,
    method: 'get',
    params: { id }
  })
}

// 根据订单号查询订单
export function getOrderByOrderNo(orderNo) {
  return request({
    url: `/order/detailByOrderNo/${orderNo}`,
    method: 'get'
  })
}

// 批量删除订单
export function batchDeleteOrder(ids) {
  return request({
    url: '/order/batchDelete',
    method: 'post',
    data: ids
  })
}

// 取消订单
export function cancelOrder(orderNo) {
  return request({
    url: '/order/cancel',
    method: 'post',
    params: { orderNo }
  })
}

// 创建订单
export function createOrder(data) {
  return request({
    url: '/order/create',
    method: 'post',
    data
  })
}
