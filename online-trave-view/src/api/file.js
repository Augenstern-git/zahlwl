import request from '@/utils/request'

export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/file/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 上传视频
export function uploadVideo(file) {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/file/upload/video',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 处理URL，确保返回完整的URL
export function getFullFileUrl(url) {
  if (!url) return '';
  
  let fullUrl = '';
  
  // 如果URL已经是完整的URL（以http://或http://开头），则直接使用
  if (url.startsWith('http://') || url.startsWith('http://')) {
    fullUrl = url;
  }
  // 如果URL以/开头，则添加基础URL
  else if (url.startsWith('/')) {
    // 根据环境获取基础URL
    const baseURL = process.env.VUE_APP_BASE_API || '';
    fullUrl = `${window.location.origin}${baseURL}${url}`;
  }
  // 其他情况，直接返回原始URL
  else {
    fullUrl = url;
  }
  
  // 添加时间戳参数，避免浏览器缓存
  const timestamp = new Date().getTime();
  if (fullUrl.includes('?')) {
    return `${fullUrl}&t=${timestamp}`;
  } else {
    return `${fullUrl}?t=${timestamp}`;
  }
}

 

