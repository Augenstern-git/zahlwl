import request from '@/utils/request';

/**
 * 新增意见反馈
 * @param {Object} data - 反馈数据
 * @example
 * {
 *   "title": "网站建议",        // 反馈标题
 *   "content": "<p>这是反馈内容</p>" // 反馈内容(富文本)
 * }
 * @returns {Promise}
 */
export function addFeedback(data) {
  return request({
    url: '/feedback/save',
    method: 'post',
    data
  });
}

/**
 * 修改意见反馈
 * @param {Object} data - 反馈数据
 * @example
 * {
 *   "id": 1,                  // 反馈ID，必填
 *   "title": "修改后的标题",     // 反馈标题
 *   "content": "<p>修改后的内容</p>" // 反馈内容(富文本)
 * }
 * @returns {Promise}
 */
export function updateFeedback(data) {
  return request({
    url: '/feedback/update',
    method: 'put',
    data
  });
}

/**
 * 获取意见反馈详情
 * @param {Number} id - 反馈ID
 * @returns {Promise}
 */
export function getFeedbackDetail(id) {
  return request({
    url: `/feedback/detail/${id}`,
    method: 'get'
  });
}

/**
 * 分页查询意见反馈
 * @param {Object} data - 查询条件
 * @example
 * {
 *   "pageNum": 1,            // 当前页码
 *   "pageSize": 10,          // 每页条数
 *   "title": "网站",          // 标题关键词，可选
 *   "startTime": "2023-01-01", // 开始时间，可选
 *   "endTime": "2023-12-31"    // 结束时间，可选
 * }
 * @returns {Promise}
 */
export function queryFeedback(data) {
  return request({
    url: '/feedback/query',
    method: 'post',
    data
  });
}

/**
 * 批量删除意见反馈
 * @param {Array<Number>} ids - 反馈ID数组
 * @example
 * // 批量删除ID为1、2、3的反馈
 * batchDeleteFeedback([1, 2, 3])
 * @returns {Promise}
 */
export function batchDeleteFeedback(ids) {
  return request({
    url: '/feedback/batchDelete',
    method: 'post',
    data: ids
  });
}

/**
 * 删除单个意见反馈
 * @param {Number} id - 反馈ID
 * @example
 * // 删除ID为1的反馈
 * deleteFeedback(1)
 * @returns {Promise}
 */
export function deleteFeedback(id) {
  return request({
    url: `/feedback/delete/${id}`,
    method: 'delete'
  });
} 