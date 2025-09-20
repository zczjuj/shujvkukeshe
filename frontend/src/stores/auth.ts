import { defineStore } from 'pinia'

interface UserInfo { userId: number; username: string }

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: (localStorage.getItem('token') || ''),
    user: (localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user') as string) as UserInfo : null as UserInfo | null)
  }),
  getters: {
    isAuthed: (s) => !!s.token
  },
  actions: {
    setAuth(token: string, user: UserInfo) {
      this.token = token
      this.user = user
      localStorage.setItem('token', token)
      localStorage.setItem('user', JSON.stringify(user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
  }
})


