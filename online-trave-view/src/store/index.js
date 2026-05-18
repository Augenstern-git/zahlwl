// store/index.js
import Vue from 'vue'
import Vuex from 'vuex'
import createPersistedState from 'vuex-persistedstate'
import { getUserInfo } from '@/api/login'

Vue.use(Vuex)

export default new Vuex.Store({
  // 状态：存储应用的数据
  state: {
    user: {
      role: null,      // 用户角色：0-管理员，1-普通用户，2-商家
      roleName: null,  // 角色名称：管理员、普通用户、商家
      token: null,      // 登录令牌：用于身份验证
      // 添加用户详细信息
      id: null,
      userAccount: null,
      userName: null,
      userAvatar: null,
      userEmail: null,
      userRole: null,
      isLogin: false,
      isWord: false,
      createTime: null
    }
  },

  // 修改状态的方法：必须是同步函数
  mutations: {
    /**
     * 设置用户信息
     * @param {Object} state - Vuex状态对象
     * @param {Object} user - 用户数据对象，包含 role、roleName、token、id、userAccount、userName、userAvatar、userEmail、userRole、isLogin、isWord、createTime
     */
    SET_USER(state, user) {
      state.user = { ...state.user, ...user }
    },

    /**
     * 更新用户信息（用于个人信息更新）
     * @param {Object} state - Vuex状态对象
     * @param {Object} user - 更新后的用户数据
     */
    SET_USER_INFO(state, user) {
      state.user = { ...state.user, ...user }
    },

    /**
     * 清除用户信息
     * @param {Object} state - Vuex状态对象
     */
    CLEAR_USER(state) {
      state.user = {
        role: null,
        roleName: null,
        token: null,
        id: null,
        userAccount: null,
        userName: null,
        userAvatar: null,
        userEmail: null,
        userRole: null,
        isLogin: false,
        isWord: false,
        createTime: null
      }
    }
  },

  // 异步操作：可以包含异步逻辑
  actions: {
    /**
     * 登录成功后的处理
     * @param {Object} context - Vuex上下文对象
     * @param {Object} userData - 用户数据
     */
    loginSuccess({ commit }, userData) {
      commit('SET_USER', userData)
    },

    /**
     * 退出登录
     * @param {Object} context - Vuex上下文对象
     */
    logout({ commit }) {
      commit('CLEAR_USER')
    },

    // 添加获取用户信息的 action
    async getUserInfo({ commit }) {
      try {
        const response = await getUserInfo()
        if (response.code === 200) {
          commit('SET_USER', response.data)
          return response.data
        }
        return null
      } catch (error) {
        console.error('获取用户信息失败:', error)
        return null
      }
    }
  },

  // 计算属性：用于获取派生状态
  getters: {
    /**
     * 判断用户是否已登录
     * @param {Object} state - Vuex状态对象
     * @returns {Boolean} 是否已登录
     */
    isLoggedIn: state => !!state.user.token,

    /**
     * 获取用户角色
     * @param {Object} state - Vuex状态对象
     * @returns {Number} 用户角色
     */
    userRole: state => state.user.role,

    /**
     * 获取用户角色名称
     * @param {Object} state - Vuex状态对象
     * @returns {String} 角色名称
     */
    userRoleName: state => state.user.roleName,

    /**
     * 获取用户token
     * @param {Object} state - Vuex状态对象
     * @returns {String} 用户token
     */
    token: state => state.user.token,
    
    /**
     * 获取用户ID
     * @param {Object} state - Vuex状态对象
     * @returns {Number} 用户ID
     */
    userId: state => state.user.id
  },

  // 插件：用于扩展Vuex功能
  plugins: [
    // 持久化插件：将状态保存到localStorage
    createPersistedState({
      // 指定需要持久化的状态
      paths: ['user'],
      // 存储方式
      storage: window.localStorage,
      // 存储的key
      key: 'online-travel-vuex'
    })
  ]
})
