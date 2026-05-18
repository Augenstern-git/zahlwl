import axios from 'axios'
import { Message } from 'element-ui'
import store from '@/store'
import router from '@/router'
import CryptoUtil from '@/utils/CryptoUtil'

// 创建 axios 实例
const service = axios.create({
  baseURL: '/api/online-travel-sys/v1.0',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 从根store获取token
    const token = store.getters.token
    
    // 白名单路径，不需要token的接口
    const whiteList = [
      '/login',
      '/register',
      '/forget',
      '/email/code',
      '/captcha',
      '/terms'
    ]
    
    // 检查是否是白名单路径
    const isWhiteList = whiteList.some(path => config.url.includes(path))
    
    // 如果不是白名单且没有token，则取消请求
    if (!isWhiteList && !token) {
      // 不显示错误消息，因为路由守卫已经处理了
      console.warn('请求拦截器: 未登录，请求被拦截')
      
      // 取消请求
      const error = new Error('未登录，请求被取消');
      error.isAuthError = true;
      return Promise.reject(error);
    }
    
    // 添加token到请求头
    if (token) {
      config.headers['token'] = token
    }
    
    // 判断是否是文件上传
    if (config.url.includes('/file/upload') || 
        config.url.includes('/file/editor/image') || 
        config.url.includes('/file/editor/video') ||
        config.url.includes('/file/local/image/upload') ||
        config.url.includes('/file/local/video/upload') ||
        config.url.includes('/scenic/pics/batch/upload')) {
      // 文件上传接口不修改 Content-Type
      return config
    }
    
    // 其他接口设置 Content-Type
    config.headers['Content-Type'] = 'application/json'
    
    // 对密码相关请求进行加密
    if (config.url.includes('/login') || 
        config.url.includes('/register') || 
        config.url.includes('/updatePwd') ||
        config.url.includes('/user/insert') ||
        config.url.includes('/user/reset-password')) {
      if (config.data) {
        // 处理登录密码
        if (config.data.userPwd) {
          config.data.userPwd = CryptoUtil.encryptPassword(config.data.userPwd)
        }
        // 处理修改密码
        if (config.data.newPwd) {
          config.data.newPwd = CryptoUtil.encryptPassword(config.data.newPwd)
        }
      }
    }
    
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    
    // 如果响应成功
    if (res.code === 200) {
      return res
    }
    
    // 处理其他状态码
    if (res.code === 401) {
      // 未登录或 token 过期
      store.dispatch('logout')
      // 静默处理，不显示错误消息
      console.warn('响应拦截器: 401未授权，重定向到登录页')
      
      // 记录当前路径，用于登录后跳回
      const currentPath = router.currentRoute.fullPath
      // 确保不会重定向到忘记密码页面
      if (currentPath !== '/login' && !currentPath.includes('/forget-password')) {
        router.push({
          path: '/login',
          query: { redirect: currentPath }
        })
      } else {
        router.push('/login')
      }
      return Promise.reject(new Error('登录已过期'))
    }
    
    if (res.code === 403) {
      Message.error('没有权限访问')
      return Promise.reject(new Error('没有权限访问'))
    }

    // 处理用户被禁用的情况
    if (res.code === 403 && res.message === '账号已被禁用') {
      store.dispatch('logout')
      Message.error('账号已被禁用，请联系管理员')
      router.push('/login')
      return Promise.reject(new Error('账号已被禁用'))
    }
    
    // 其他错误
    // 检查是否是需要静默处理的错误
    const silentErrors = [
      '订单已支付，请勿重复处理'
    ];
    
    // 只有不在静默错误列表中的错误才显示提示
    if (!silentErrors.some(silent => res.message && res.message.includes(silent))) {
      Message.error(res.message || '请求失败');
    }
    
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  error => {
    console.error('响应错误:', error)
    
    // 处理自定义的认证错误，不显示消息
    if (error.isAuthError) {
      return Promise.reject(error);
    }
    
    // 处理网络错误
    if (error.response) {
      switch (error.response.status) {
        case 401:
          store.dispatch('logout')
          // 静默处理，不显示错误消息
          console.warn('响应拦截器: 401未授权，重定向到登录页')
          
          // 记录当前路径，用于登录后跳回
          const currentPath = router.currentRoute.fullPath
          // 确保不会重定向到忘记密码页面
          if (currentPath !== '/login' && !currentPath.includes('/forget-password')) {
            router.push({
              path: '/login',
              query: { redirect: currentPath }
            })
          } else {
            router.push('/login')
          }
          return Promise.reject(new Error('登录已过期'))
        case 403:
          Message.error('没有权限访问')
          return Promise.reject(new Error('没有权限访问'))
        case 500:
          // 检查是否是需要静默处理的错误
          const silentErrors = [
            '订单已支付，请勿重复处理'
          ];
          
          const errorMessage = error.response.data?.message || '服务器错误';
          
          // 处理身份认证异常的情况
          if (errorMessage.includes('身份认证异常') || errorMessage.includes('请先登录')) {
            store.dispatch('logout')
            // 静默处理，不显示错误消息
            console.warn('响应拦截器: 身份认证异常，重定向到登录页')
            
            // 检查是否已经在登录页
            const currentPath = router.currentRoute.fullPath;
            if (currentPath !== '/login') {
              router.push('/login')
            }
            return Promise.reject(new Error('身份认证异常'))
          }
          
          // 只有不在静默错误列表中的错误才显示提示
          if (!silentErrors.some(silent => errorMessage.includes(silent))) {
            Message.error('服务器错误，请稍后重试');
          }
          return Promise.reject(new Error('服务器错误'));
        default:
          const defaultErrorMessage = error.response.data?.message || '请求失败';
          
          // 处理身份认证异常的情况
          if (defaultErrorMessage.includes('身份认证异常') || defaultErrorMessage.includes('请先登录')) {
            store.dispatch('logout')
            // 静默处理，不显示错误消息
            console.warn('响应拦截器: 身份认证异常，重定向到登录页')
            
            // 检查是否已经在登录页
            const currentPath = router.currentRoute.fullPath;
            if (currentPath !== '/login') {
              router.push('/login')
            }
            return Promise.reject(new Error('身份认证异常'))
          }
          
          // 只有不在静默错误列表中的错误才显示提示
          if (!silentErrors.some(silent => defaultErrorMessage.includes(silent))) {
            Message.error(defaultErrorMessage);
          }
          return Promise.reject(new Error(defaultErrorMessage));
      }
    }
    
    // 检查是否为身份认证异常的消息
    if (error.message && (error.message.includes('身份认证异常') || error.message.includes('请先登录'))) {
      store.dispatch('logout')
      // 静默处理，不显示错误消息
      console.warn('响应拦截器: 身份认证异常，重定向到登录页')
      
      // 检查是否已经在登录页
      const currentPath = router.currentRoute.fullPath;
      if (currentPath !== '/login') {
        router.push({
          path: '/login',
          query: currentPath !== '/login' ? { redirect: currentPath } : null
        })
      }
      return Promise.reject(new Error('身份认证异常'))
    }

    // 处理请求超时
    if (error.code === 'ECONNABORTED' && error.message.includes('timeout')) {
      return retryRequest(error)
    }
    
    Message.error('网络错误，请检查网络连接')
    return Promise.reject(new Error('网络错误'))
  }
)

// 请求重试配置
const retryConfig = {
  retries: 2,
  retryDelay: 1000,
  retryableStatus: [408, 429, 500, 502, 503, 504]
}

// 请求重试函数
const retryRequest = async (error) => {
  const config = error.config
  if (!config || !retryConfig.retries) {
    return Promise.reject(error)
  }

  config.__retryCount = config.__retryCount || 0

  if (config.__retryCount >= retryConfig.retries) {
    return Promise.reject(error)
  }

  config.__retryCount += 1
  const backoff = new Promise(resolve => {
    setTimeout(() => {
      resolve()
    }, retryConfig.retryDelay || 1000)
  })

  await backoff
  return service(config)
}

export default service