import request from '@/utils/request'

// 新增景点攻略
export function saveStrategy(data) {
  return request({
    url: '/scenicStrategy/save',
    method: 'post',
    data: data
  })
}

// 审核景点攻略
export function auditStrategy(id, params) {
  return request({
    url: `/scenicStrategy/audit/${id}`,
    method: 'post',
    params: params,
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded'
    }
  })
}

// 修改景点攻略
export function updateStrategy(data) {
  return request({
    url: '/scenicStrategy/update',
    method: 'put',
    data: data
  })
}

// 批量删除景点攻略
export function batchDeleteStrategy(data) {
  return request({
    url: '/scenicStrategy/batchDelete',
    method: 'post',
    data: data
  })
}

// 查询攻略列表
export function queryStrategyList(data) {
  return request({
    url: '/scenicStrategy/queryList',
    method: 'post',
    data: data
  })
}

// 查询用户发表的攻略
export function queryUserStrategy(data) {
  return request({
    url: '/scenicStrategy/queryUser',
    method: 'post',
    data: data
  })
}

// 查询景点攻略
export function queryStrategy(data) {
  return request({
    url: '/scenicStrategy/query',
    method: 'post',
    data: data
  })
} 