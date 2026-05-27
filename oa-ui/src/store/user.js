import { defineStore } from 'pinia'
import { login, getUserInfo, logout } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: {},
    roles: [],
    permissions: []
  }),
  actions: {
    async login(username, password) {
      const res = await login({ username, password })
      this.token = res.data.token
      localStorage.setItem('token', res.data.token)
      return res
    },
    async getUserInfo() {
      const res = await getUserInfo()
      this.userInfo = res.data.user
      this.roles = res.data.roles
      this.permissions = res.data.permissions
      return res.data
    },
    async logout() {
      try {
        await logout()
      } catch (e) {}
      this.token = ''
      this.userInfo = {}
      this.roles = []
      this.permissions = []
      localStorage.removeItem('token')
    }
  }
})
