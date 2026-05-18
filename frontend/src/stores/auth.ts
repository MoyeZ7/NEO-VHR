import { defineStore } from 'pinia'
import { authApi } from '@/api/modules'
import type { LoginUser, MenuNode } from '@/types'

interface AuthState {
  token: string
  user: LoginUser | null
  menus: MenuNode[]
  ready: boolean
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: localStorage.getItem('neo-vhr-token') || '',
    user: null,
    menus: [],
    ready: false
  }),
  getters: {
    permissions: (state) => state.user?.permissions || [],
    can: (state) => (permission: string) => state.user?.permissions.includes('*:*:*') || state.user?.permissions.includes(permission)
  },
  actions: {
    async login(username: string, password: string) {
      const result = await authApi.login({ username, password })
      this.applySession(result.token || '', result.user, result.menus)
    },
    async bootstrap() {
      if (!this.token) return
      const result = await authApi.me()
      this.applySession(this.token, result.user, result.menus)
    },
    applySession(token: string, user: LoginUser, menus: MenuNode[]) {
      this.token = token
      if (token) localStorage.setItem('neo-vhr-token', token)
      this.user = user
      this.menus = menus
      this.ready = true
    },
    logout() {
      this.token = ''
      this.user = null
      this.menus = []
      this.ready = false
      localStorage.removeItem('neo-vhr-token')
    }
  }
})
