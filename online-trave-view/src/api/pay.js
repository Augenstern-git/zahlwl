import request from '@/utils/request'

// 创建订单
export function createOrder(data) {
  return request({
    url: '/pay/order/create',
    method: 'post',
    data
  })
}

// 获取订单详情
export function getOrderDetail(orderId) {
  return request({
    url: `/pay/order/${orderId}`,
    method: 'get'
  })
}

// 支付订单
export function payOrder(data) {
  return request({
    url: '/pay/order/pay',
    method: 'post',
    data
  })
}

// 取消订单
export function cancelOrder(orderId) {
  return request({
    url: `/pay/order/cancel/${orderId}`,
    method: 'post'
  })
}

// 获取支付方式列表
export function getPaymentMethods() {
  return request({
    url: '/pay/methods',
    method: 'get'
  })
}

// 查询订单支付状态
export function queryOrderStatus(orderId) {
  return request({
    url: `/pay/order/status/${orderId}`,
    method: 'get'
  })
}

// 删除订单
export function deleteOrder(orderId) {
  return request({
    url: `/pay/order/${orderId}`,
    method: 'delete'
  })
}

// 批量删除订单
export function batchDeleteOrders(orderIds) {
  return request({
    url: '/pay/order/batch',
    method: 'delete',
    data: { orderIds }
  })
}

// 创建支付宝支付订单
export function createAlipayOrder(orderNo) {
  return request({
    url: `/alipay/pay?orderNo=${orderNo}`,
    method: 'get'
  })
}

// 查询支付宝订单状态
export function queryAlipayOrder(orderNo) {
  return request({
    url: `/alipay/query?orderNo=${orderNo}`,
    method: 'get'
  })
} 