import request from '@/utils/request'

// 提交景区评分
export function submitScenicRating(data) {
  return request({
    url: '/scenicRating/save',
    method: 'post',
    data
  })
}

// 查询景区评分
export function queryScenicRatings(data) {
  return request({
    url: '/scenicRating/query',
    method: 'post',
    data
  })
}

// 获取景区评分统计
export function getScenicRatingSummary(scenicId) {
  return request({
    url: `/scenicRating/summary/${scenicId}`,
    method: 'get'
  })
}

// 获取用户对景区的评分
export function getUserScenicRating(scenicId, userId) {
  const data = {
    scenicId,
    userId
  };
  return request({
    url: '/scenicRating/query',
    method: 'post',
    data
  })
} 