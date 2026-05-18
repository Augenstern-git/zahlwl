import request from '@/utils/request';

/**
 * 新增评论
 * @param {Object} data - 评论数据
 * @example
 * {
 *   "userId": 1,              // 用户ID
 *   "contentId": 100,         // 内容ID
 *   "contentType": "article", // 内容类型（article文章/scenic景点/strategy攻略等）
 *   "content": "这是一条评论内容", // 评论内容
 *   "parentId": 0,            // 父评论ID，0表示顶级评论
 *   "images": ["url1", "url2"] // 评论图片，可选
 * }
 * @returns {Promise}
 */
export function addEvaluation(data) {
  return request({
    url: '/evaluations/insert',
    method: 'post',
    data
  });
}

/**
 * 修改评论
 * @param {Object} data - 评论数据
 * @example
 * {
 *   "id": 1,                 // 评论ID，必填
 *   "content": "修改后的评论内容", // 评论内容
 *   "images": ["url1", "url3"] // 修改后的图片列表
 * }
 * @returns {Promise}
 */
export function updateEvaluation(data) {
  return request({
    url: '/evaluations/update',
    method: 'put',
    data
  });
}

/**
 * 查询内容下的全部评论
 * @param {Number} contentId - 内容ID
 * @param {String} contentType - 内容类型
 * @example
 * // 调用示例
 * getEvaluationsByContent(100, 'article')
 * @returns {Promise}
 */
export function getEvaluationsByContent(contentId, contentType) {
  return request({
    url: `/evaluations/list/${contentId}/${contentType}`,
    method: 'get'
  });
}

/**
 * 分页查询评论
 * @param {Object} data - 查询条件
 * @example
 * {
 *   "pageNum": 1,            // 当前页码
 *   "pageSize": 10,          // 每页条数
 *   "userId": 1,             // 用户ID，可选
 *   "contentId": 100,        // 内容ID，可选
 *   "contentType": "article", // 内容类型（article文章/scenic景点/strategy攻略），可选
 *   "startTime": "2023-01-01", // 开始时间，可选
 *   "endTime": "2023-12-31",   // 结束时间，可选
 * }
 * @returns {Promise}
 */
export function queryEvaluations(data) {
  return request({
    url: '/evaluations/query',
    method: 'post',
    data
  });
}

/**
 * 批量删除评论
 * @param {Array<Number>} ids - 评论ID数组
 * @example
 * // 批量删除ID为1、2、3的评论
 * batchDeleteEvaluations([1, 2, 3])
 * @returns {Promise}
 */
export function batchDeleteEvaluations(ids) {
  return request({
    url: '/evaluations/batchDelete',
    method: 'post',
    data: ids
  });
}

/**
 * 删除单个评论
 * @param {Number} id - 评论ID
 * @example
 * // 删除ID为1的评论
 * deleteEvaluation(1)
 * @returns {Promise}
 */
export function deleteEvaluation(id) {
  return request({
    url: `/evaluations/delete/${id}`,
    method: 'delete'
  });
} 