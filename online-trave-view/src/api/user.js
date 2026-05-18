import request from '@/utils/request'

// 查询用户列表
export function queryUserList(params) {
  return request({
    url: '/user/query',
    method: 'post',
    data: {
      current: params.pageNum,  // 直接使用页码，不进行转换
      size: params.pageSize,    // 每页条数
      userAccount: params.userAccount || '',
      userName: params.userName || '',
      userEmail: params.userEmail || '',
      role: params.userRole === undefined || params.userRole === null || params.userRole === '' ? null : Number(params.userRole),
      isLogin: params.isLogin === undefined ? null : params.isLogin,
      isWord: params.isWord === undefined ? null : params.isWord
    }
  })
}

// 查询指定用户详情
export function getUserDetail(id) {
  return request({
    url: `/user/getById/${id}`,
    method: 'get'
  })
}

// 新增用户
export function insertUser(data) {
  return request({
    url: '/user/insert',
    method: 'post',
    data
  })
}

// 更新用户
export function updateUser(data) {
  return request({
    url: '/user/backUpdate',
    method: 'put',
    data
  })
}

// 更新用户个人信息
export function updateUserProfile(data) {
  return request({
    url: '/user/update',
    method: 'post',
    data
  })
}

// 删除用户
export function deleteUser(id) {
  return request({
    url: `/user/delete/${id}`,
    method: 'delete'
  })
}

// 批量删除用户
export function batchDeleteUsers(ids) {
  return request({
    url: '/user/batchDelete',
    method: 'delete',
    data: ids
  })
}

// 更新用户登录状态
export function updateLoginStatus(id, isLogin) {
  return request({
    url: '/user/backUpdate',
    method: 'put',
    data: { id, isLogin }
  })
}

// 更新用户禁言状态
export function updateWordStatus(id, isWord) {
  return request({
    url: '/user/backUpdate',
    method: 'put',
    data: { id, isWord }
  })
}

// 更新用户密码
export function updatePassword(data) {
  return request({
    url: '/user/updatePwd',
    method: 'post',
    data
  })
}

// 用户登录
export function login(data) {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

// 获取用户信息
export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

// 获取用户列表
export function getUserList(data) {
  return request({
    url: '/user/list',
    method: 'post',
    data
  })
}

// 添加用户
export function addUser(data) {
  return request({
    url: '/user/add',
    method: 'post',
    data
  })
}

// 修改用户状态
export function updateUserStatus(id, status) {
  return request({
    url: `/user/status/${id}/${status}`,
    method: 'put'
  })
}

// 重置用户密码
export function resetUserPassword(id) {
  return request({
    url: `/user/resetPassword/${id}`,
    method: 'put'
  })
}

// 用户登出
export function logout() {
  return request({
    url: '/user/logout',
    method: 'post'
  })
}

// 重置密码
export function resetPassword(data) {
  return request({
    url: '/user/reset-password',
    method: 'post',
    data
  })
} 