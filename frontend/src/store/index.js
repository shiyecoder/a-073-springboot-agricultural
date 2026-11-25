import { defineStore } from 'pinia'
import { login as loginApi } from '@/api/auth'
import { getProfileInfo } from '@/api/profile'
import { resetRouter } from '@/router'

/**
 * 用户状态管理（Pinia Store）
 * 管理用户的登录状态、Token、用户信息等
 */
export const useUserStore = defineStore('user', {
  // 状态定义
  state: () => ({
    // 从 localStorage 中恢复 Token（页面刷新后保持登录状态）
    token: localStorage.getItem('token') || '',
    // 从 localStorage 中恢复用户信息
    userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}')
  }),

  // 计算属性
  getters: {
    /** 是否已登录 */
    isLoggedIn: (state) => !!state.token,
    /** 用户头像 */
    avatar: (state) => state.userInfo.avatar || ''
  },

  // 操作方法
  actions: {
    /**
     * 用户登录
     * @param {Object} loginData - 登录信息（用户名、密码）
     */
    async login(loginData) {
      const res = await loginApi(loginData)
      // 保存 Token 到 state 和 localStorage
      this.token = res.data.token
      localStorage.setItem('token', res.data.token)
      return res
    },

    /**
     * 用户登出
     * 清除 Token 和用户信息
     */
    logout() {
      this.token = ''
      this.userInfo = {}
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      // 重置动态路由，确保下次登录重新加载菜单
      resetRouter()
    },

    /**
     * 获取当前登录用户的信息
     */
    async getUserInfo() {
      const res = await getProfileInfo()
      this.userInfo = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
      return res
    },

    /**
     * 更新用户信息（本地状态和缓存）
     * @param {Object} info - 新的用户信息
     */
    updateUserInfo(info) {
      this.userInfo = { ...this.userInfo, ...info }
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
    }
  }
})
