import request from '@/utils/request'

// 新增门票
export function saveTicketPrice(data) {
  return request({
    url: '/ticketPrice/save',
    method: 'post',
    data
  })
}

// 修改门票
export function updateTicketPrice(data) {
  return request({
    url: '/ticketPrice/update',
    method: 'put',
    data
  })
}

// 批量删除门票
export function batchDeleteTicketPrices(ids) {
  return request({
    url: '/ticketPrice/batchDelete',
    method: 'post',
    data: ids
  })
}

// 查询门票列表
export function queryTicketPrices(params) {
  return request({
    url: '/ticketPrice/query',
    method: 'post',
    data: params
  })
} 