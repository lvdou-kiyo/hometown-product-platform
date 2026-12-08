import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '../api'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('market_token') || '')
  const user = ref(JSON.parse(localStorage.getItem('market_user') || 'null'))
  const isLoggedIn = computed(() => Boolean(token.value && user.value))
  const role = computed(() => user.value?.role || '')

  function persist() {
    if (token.value) localStorage.setItem('market_token', token.value)
    else localStorage.removeItem('market_token')
    if (user.value) localStorage.setItem('market_user', JSON.stringify(user.value))
    else localStorage.removeItem('market_user')
  }

  async function login(payload) {
    const data = await authApi.login(payload)
    token.value = data.token
    user.value = data.user
    persist()
    return data.user
  }

  async function refreshUser() {
    user.value = await authApi.me()
    persist()
    return user.value
  }

  function setUser(next) {
    user.value = next
    persist()
  }

  function logout() {
    token.value = ''
    user.value = null
    persist()
  }

  return { token, user, isLoggedIn, role, login, refreshUser, setUser, logout }
})
