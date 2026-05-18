import request from '@/utils/request'

/**
 * 查询前台展示的轮播图列表
 * @returns {Promise}
 */
export function queryFrontList() {
  return request({
    url: '/carousel/queryFrontList',
    method: 'get'
  })
}

/**
 * 查询轮播图列表（后台管理）
 * @param {Object} data 查询参数
 * @returns {Promise}
 */
export function queryCarouselList(data) {
  return request({
    url: '/carousel/query',
    method: 'post',
    data
  })
}

/**
 * 新增轮播图
 * @param {Object} data 轮播图数据
 * @returns {Promise}
 */
export function saveCarousel(data) {
  return request({
    url: '/carousel/save',
    method: 'post',
    data
  })
}

/**
 * 修改轮播图
 * @param {Object} data 轮播图数据
 * @returns {Promise}
 */
export function updateCarousel(data) {
  return request({
    url: '/carousel/update',
    method: 'post',
    data
  })
}

/**
 * 批量删除轮播图
 * @param {Array} ids 轮播图ID数组
 * @returns {Promise}
 */
export function batchDeleteCarousel(ids) {
  return request({
    url: '/carousel/batchDelete',
    method: 'post',
    data: ids
  })
} 

