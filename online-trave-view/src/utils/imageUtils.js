import { DEFAULT_IMAGE_URL } from '@/utils/constants'

/**
 * 格式化图片URL，处理空URL和本地开发环境URL
 * @param {string} url - 图片URL
 * @returns {string} - 处理后的URL
 */
export function formatImageUrl(url) {
  if (!url || url === 'null' || url === 'undefined') {
    return DEFAULT_IMAGE_URL;
  }
  
  // 处理本地开发环境URL
  if (url.includes('localhost')) {
    // 获取环境变量中的API基础路径
    const baseUrl = process.env.VUE_APP_BASE_API || '';
    
    // 提取相对路径部分
    if (url.includes('/api/')) {
      const relativePath = url.split('/api/')[1];
      return `${baseUrl}/api/${relativePath}`;
    }
  }
  
  return url;
}

/**
 * 处理图片加载错误
 * @param {Event} event - 错误事件对象
 */
export function handleImageError(event) {
  if (event && event.target) {
    event.target.src = DEFAULT_IMAGE_URL;
    // 防止死循环（如果默认图片也加载失败）
    event.target.onerror = null;
  }
}

/**
 * 为兼容性保留的getImageUrl函数
 * @param {string} url - 图片URL
 * @returns {string} - 处理后的URL
 */
export function getImageUrl(url) {
  return formatImageUrl(url);
}

/**
 * 为兼容性保留的getFileUrl函数
 * @param {string} url - 图片URL
 * @returns {string} - 处理后的URL
 */
export function getFileUrl(url) {
  return formatImageUrl(url);
}

/**
 * 预加载图片
 * @param {string} url - 图片URL
 * @returns {Promise} - 返回Promise对象
 */
export function preloadImage(url) {
  return new Promise((resolve, reject) => {
    if (!url) {
      reject(new Error('图片URL为空'))
      return
    }
    
    const img = new Image()
    img.onload = () => resolve(img)
    img.onerror = () => reject(new Error('图片加载失败'))
    img.src = url
  })
}