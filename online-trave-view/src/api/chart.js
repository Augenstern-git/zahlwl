import request from '@/utils/request'


/**
 * 获取订单统计数据
 * @returns {Promise}
 */
export function getOrderStatistics() {
  return request({
    url: '/views/order/statistics',
    method: 'get'
  })
}

/**
 * 获取用户统计数据
 * @returns {Promise}
 */
export function getUserStatistics() {
  return request({
    url: '/views/user/statistics',
    method: 'get'
  })
}

/**
 * 获取景区统计数据
 * @returns {Promise}
 */
export function getScenicStatistics() {
  return request({
    url: '/views/scenic/statistics',
    method: 'get'
  })
}

/**
 * 获取订单趋势数据（按日期）
 * @param {Object} params - 查询参数 { startDate, endDate }
 * @returns {Promise}
 */
export function getOrderTrend(params) {
  return request({
    url: '/views/order/trend',
    method: 'get',
    params
  })
}

/**
 * 获取景区访问量排名
 * @param {Object} params - 查询参数 { limit }
 * @returns {Promise}
 */
export function getScenicVisitRank(params) {
  return request({
    url: '/views/scenic/visitRank',
    method: 'get',
    params
  })
}

/**
 * 获取景区评分排名
 * @param {Object} params - 查询参数 { limit }
 * @returns {Promise}
 */
export function getScenicRatingRank(params) {
  return request({
    url: '/views/scenic/ratingRank',
    method: 'get',
    params
  })
}

/**
 * 获取用户增长趋势
 * @param {Object} params - 查询参数 { period: 'day'|'week'|'month'|'year' }
 * @returns {Promise}
 */
export function getUserGrowthTrend(params) {
  return request({
    url: '/views/user/growthTrend',
    method: 'get',
    params
  })
} 