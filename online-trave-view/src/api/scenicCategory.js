import request from '@/utils/request'

// 查询景区分类列表
export function queryCategories(params) {
  return request({
    url: '/scenicCategory/query',
    method: 'post',
    data: params
  })
}

// 新增景区分类
export function saveCategory(data) {
  return request({
    url: '/scenicCategory/save',
    method: 'post',
    data: data
  })
}

// 修改景区分类
export function updateCategory(data) {
  return request({
    url: '/scenicCategory/update',
    method: 'put',
    data: data
  })
}

// 批量删除景区分类
export function batchDeleteCategories(ids) {
  return request({
    url: '/scenicCategory/batchDelete',
    method: 'post',
    data: ids
  })
} 