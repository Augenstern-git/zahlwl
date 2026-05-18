import request from '@/utils/request'

/**
 * 添加收藏
 * @param {Object} data - 请求参数
 * @param {Number} data.scenicAreaId - 景区ID
 * @returns {Promise}
 */
export function addFavorite(data) {
  return request({
    url: '/userFavorite/add',
    method: 'post',
    params: data
  })
}

/**
 * 取消收藏
 * @param {Object} data - 请求参数
 * @param {Number} data.scenicAreaId - 景区ID
 * @returns {Promise}
 */
export function cancelFavorite(data) {
  return request({
    url: '/userFavorite/cancel',
    method: 'post',
    params: data
  })
}

/**
 * 查询用户收藏列表
 * @param {Object} params - 请求参数
 * @param {Number} [params.pageNum=1] - 页码
 * @param {Number} [params.pageSize=10] - 每页大小
 * @returns {Promise}
 */
export function getUserFavorites(params) {
  return request({
    url: '/userFavorite/list',
    method: 'get',
    params
  })
}

/**
 * 检查用户是否已收藏
 * @param {Object} params - 请求参数
 * @param {Number} params.scenicAreaId - 景区ID
 * @returns {Promise}
 */
export function checkUserFavorite(params) {
  return request({
    url: '/userFavorite/check',
    method: 'get',
    params
  })
} 