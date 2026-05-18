import request from '@/utils/request'

// 查询公告列表
export function queryAnnouncementList(data) {
  return request({
    url: '/announcement/query',
    method: 'post',
    data
  })
}

// 新增公告
export function addAnnouncement(data) {
  return request({
    url: '/announcement/save',
    method: 'post',
    data
  })
}

// 修改公告
export function updateAnnouncement(data) {
  return request({
    url: '/announcement/update',
    method: 'put',
    data
  })
}

// 批量删除公告
export function batchDeleteAnnouncement(ids) {
  return request({
    url: '/announcement/batchDelete',
    method: 'post',
    data: ids
  })
}

// 获取最新公告
export function getLatestAnnouncement() {
  return request({
    url: '/announcement/latest',
    method: 'get'
  })
} 