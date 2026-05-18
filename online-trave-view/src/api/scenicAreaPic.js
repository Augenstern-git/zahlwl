import request from '@/utils/request'

// 批量上传图片并保存
export function batchUploadScenicAreaPics(data) {
  return request({
    url: '/scenic/pics/batch/upload',
    method: 'post',
    data: data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 批量删除景区图片
export function batchDeleteScenicAreaPics(ids) {
  return request({
    url: '/scenic/pics/batch/delete',
    method: 'delete',
    data: ids,
    headers: {
      'Content-Type': 'application/json'
    }
  })
}

// 批量更新景区图片
export function batchUpdateScenicAreaPics(data) {
  return request({
    url: '/scenic/pics/batch/update',
    method: 'put',
    data: data
  })
}

// 查询景区图片列表
export function queryScenicAreaPics(params) {
  return request({
    url: '/scenic/pics/list',
    method: 'get',
    params: params
  })
}

// 根据景区ID获取所有图片
export function getScenicAreaPicsByAreaId(scenicAreaId) {
  return request({
    url: `/scenic/pics/area/${scenicAreaId}`,
    method: 'get'
  })
} 