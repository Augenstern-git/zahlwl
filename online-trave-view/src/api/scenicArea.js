import request from '@/utils/request'

// 新增景区
export function saveScenicArea(data) {
  return request({
    url: '/scenicArea/save',
    method: 'post',
    data
  })
}

// 修改景区
export function updateScenicArea(data) {
  return request({
    url: '/scenicArea/update',
    method: 'put',
    data
  })
}

// 批量删除景区
export function batchDeleteScenicAreas(ids) {
  return request({
    url: '/scenicArea/batchDelete',
    method: 'post',
    data: ids
  })
}

// 查询景区列表
export function queryScenicAreas(params) {
  return request({
    url: '/scenicArea/query',
    method: 'post',
    data: params
  })
}

// 更新景区状态
export function updateScenicAreaStatus(id, status) {
  return request({
    url: `/scenicArea/status/${id}/${status}`,
    method: 'put'
  })
}

// 获取景区详情
export function getScenicDetail(id) {
  return request({
    url: `/scenicArea/detail/${id}`,
    method: 'get'
  })
} 