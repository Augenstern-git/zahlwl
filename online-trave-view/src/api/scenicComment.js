import request from '@/utils/request'

// 获取景区评论列表
export function getScenicComments(contentId) {
  return request({
    url: `/evaluations/list/${contentId}/scenic`,
    method: 'get'
  })
}

// 分页查询评论
export function queryScenicComments(data) {
  return request({
    url: '/evaluations/query',
    method: 'post',
    data
  })
}

// 添加景区评论
export function addScenicComment(data) {
  return request({
    url: '/evaluations/insert',
    method: 'post',
    data
  })
}

// 修改评论
export function updateScenicComment(data) {
  return request({
    url: '/evaluations/update',
    method: 'put',
    data
  })
}

// 删除评论
export function deleteScenicComment(id) {
  return request({
    url: `/evaluations/delete/${id}`,
    method: 'delete'
  })
}

// 批量删除评论（管理员）
export function batchDeleteScenicComments(ids) {
  return request({
    url: '/evaluations/batchDelete',
    method: 'post',
    data: ids
  })
}

/**
 * 评论点赞/取消点赞
 * @param {Number} id - 评论ID
 * @returns {Promise} - 返回点赞状态和数量
 */
export function toggleCommentUpvote(id) {
  return request({
    url: `/evaluations/upvote/${id}`,
    method: 'post'
  })
}

