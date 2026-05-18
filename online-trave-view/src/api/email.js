import request from '@/utils/request'

// 发送邮箱验证码
export function sendEmailCode(email) {
  return request({
    url: '/email/code',
    method: 'post',
    data: { email }
  })
}