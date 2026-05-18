import request from '@/utils/request'

// 查询分类列表
export function queryCategories(data) {
  return request({
    url: '/scenicInfoCategory/query',
    method: 'post',
    data
  })
}

// 新增分类
export function addCategory(data) {
  return request({
    url: '/scenicInfoCategory/save',
    method: 'post',
    data
  })
}

// 修改分类
export function updateCategory(data) {
  return request({
    url: '/scenicInfoCategory/update',
    method: 'post',
    data
  })
}

// 批量删除分类
export function batchDeleteCategories(ids) {
  return request({
    url: '/scenicInfoCategory/batchDelete',
    method: 'post',
    data: ids
  })
} 