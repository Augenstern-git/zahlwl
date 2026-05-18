const TOKEN_KEY = 'online-travel-token'

/**
 * 获取token
 * @returns {string} token值
 */
export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

/**
 * 设置token
 * @param {string} token - token值
 */
export function setToken(token) {
  return localStorage.setItem(TOKEN_KEY, token)
}

/**
 * 移除token
 */
export function removeToken() {
  return localStorage.removeItem(TOKEN_KEY)
} 