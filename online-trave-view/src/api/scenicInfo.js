import request from '@/utils/request'

// 查询资讯列表
export function queryInfoList(data) {
  return request({
    url: '/scenicInfo/query',
    method: 'post',
    data
  })
}

// 新增资讯
export function addInfo(data) {
  return request({
    url: '/scenicInfo/save',
    method: 'post',
    data
  })
}

// 修改资讯
export function updateInfo(data) {
  return request({
    url: '/scenicInfo/update',
    method: 'put',
    data
  })
}

// 批量删除资讯
export function batchDeleteInfo(ids) {
  return request({
    url: '/scenicInfo/batchDelete',
    method: 'post',
    data: ids
  })
}

// 更新浏览量
export function updatePageview(id) {
  return request({
    url: `/scenicInfo/pageview/${id}`,
    method: 'put'
  })
}

// 更新发布状态
export function updateInfoStatus(id, infoStatus) {
  return request({
    url: `/scenicInfo/status/${id}/${infoStatus}`,
    method: 'put'
  })
} 