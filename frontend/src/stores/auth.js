import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, register } from '@/api/auth'
import { setToken, removeToken } from '@/utils/auth'

const TOKEN_TTL_MS = 24 * 60 * 60 * 1000 // 24h

export const useAuthStore = defineStore(
  'auth',
  () => {
    const token = ref('')
    const userInfo = ref(null)
    const expiresAt = ref(0)

    const isAuthenticated = computed(() => !!token.value)
    const isExpired = () => expiresAt.value !== 0 && Date.now() > expiresAt.value

    const clearState = () => {
      token.value = ''
      userInfo.value = null
      expiresAt.value = 0
      removeToken()
    }

    const checkAndExpire = () => {
      if (isExpired()) clearState()
    }

    checkAndExpire()

    async function loginAction(loginData) {
      const response = await login(loginData)
      token.value = response.data.token
      userInfo.value = response.data.userInfo
      expiresAt.value = Date.now() + TOKEN_TTL_MS
      setToken(response.data.token)
      return response
    }

    async function registerAction(registerData) {
      const response = await register(registerData)
      token.value = response.data.token
      userInfo.value = response.data.userInfo
      expiresAt.value = Date.now() + TOKEN_TTL_MS
      setToken(response.data.token)
      return response
    }

    function logout() {
      clearState()
    }

    return {
      token,
      userInfo,
      expiresAt,
      isAuthenticated,
      isExpired,
      loginAction,
      registerAction,
      logout
    }
  },
  {
    persist: true
  }
)

