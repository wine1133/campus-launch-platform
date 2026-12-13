import { defineStore } from 'pinia'
import http from '../api/http'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('campus_token') || '',
    user: JSON.parse(localStorage.getItem('campus_user') || 'null')
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    role: (state) => state.user?.role || '',
    homePath: () => '/portal/dashboard'
  },
  actions: {
    persist() {
      if (this.token) localStorage.setItem('campus_token', this.token)
      else localStorage.removeItem('campus_token')
      if (this.user) localStorage.setItem('campus_user', JSON.stringify(this.user))
      else localStorage.removeItem('campus_user')
    },
    async login(payload) {
      const data = await http.post('/api/auth/login', payload)
      this.token = data.token
      this.user = data.user
      this.persist()
      return data.user
    },
    async register(payload) {
      const data = await http.post('/api/auth/register', payload)
      this.token = data.token
      this.user = data.user
      this.persist()
      return data.user
    },
    async fetchMe() {
      if (!this.token) return null
      this.user = await http.get('/api/auth/me')
      this.persist()
      return this.user
    },
    async updateProfile(payload) {
      this.user = await http.put('/api/auth/profile', payload)
      this.persist()
      return this.user
    },
    logout() {
      this.token = ''
      this.user = null
      this.persist()
    }
  }
})
