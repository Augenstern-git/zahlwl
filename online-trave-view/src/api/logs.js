import request from '@/utils/request'

/**
 * 分页查询日志
 */
export function selectLogsByPage(params) {
  return request({
    url: '/logs/selectByPage',
    method: 'get',
    params
  })
}

/**
 * 删除日志
 */
export function deleteLog(id) {
  return request({
    url: `/logs/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除日志
 */
export function batchDeleteLogs(ids) {
  return request({
    url: '/logs/delete/batch',
    method: 'delete',
    data: ids
  })
} 