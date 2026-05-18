import axios from 'axios'

// 聊天API前缀
const API_PREFIX = '/api/online-travel-sys/v1.0/chat'

/**
 * 发送聊天消息获取回复
 * @param {Object} data 消息数据
 * @param {String} data.content 消息内容
 * @param {String} data.conversationId 会话ID
 * @param {Array} data.history 历史消息列表
 * @returns {Promise} API响应Promise
 */
export function sendMessage(data) {
  return axios({
    url: `${API_PREFIX}/send`,
    method: 'post',
    data
  })
}

/**
 * 创建新的会话
 * @returns {Promise} API响应Promise
 */
export function createNewConversation() {
  return axios({
    url: `${API_PREFIX}/new`,
    method: 'get'
  })
} 