import request from '@/utils/request'

// 用户注册
export function register(data) {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

// 检查账号是否已存在
export function checkAccount(account) {
  return request({
    url: `/user/check-account/${account}`,
    method: 'get'
  })
} 