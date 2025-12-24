import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/services/api'

export const useAuthStore = defineStore('auth', () => {
  // State
  const user = ref(null)
  const isLoggedIn = ref(false)
  const isLoading = ref(false)

  // Getters
  const isAdmin = computed(() => user.value?.role === 'ADMIN')
  const userId = computed(() => user.value?.id || null)
  const username = computed(() => user.value?.username || '')
  const nickname = computed(() => user.value?.nickname || user.value?.username || '')

  // Actions
  async function login(credentials) {
    isLoading.value = true
    try {
      const response = await api.post('/users/login', credentials)
      if (response.data.success) {
        user.value = response.data.user
        isLoggedIn.value = true
        return { success: true, message: response.data.message }
      } else {
        return { success: false, message: response.data.message }
      }
    } catch (error) {
      const message = error.response?.data?.message || '로그인에 실패했습니다.'
      return { success: false, message }
    } finally {
      isLoading.value = false
    }
  }

  async function logout() {
    try {
      await api.post('/users/logout')
      user.value = null
      isLoggedIn.value = false
      return { success: true, message: '로그아웃되었습니다.' }
    } catch (error) {
      console.error('로그아웃 실패:', error)
      // 로그아웃은 실패해도 클라이언트 상태는 초기화
      user.value = null
      isLoggedIn.value = false
      return { success: true, message: '로그아웃되었습니다.' }
    }
  }

  async function checkSession() {
    try {
      const response = await api.get('/users/session')
      if (response.data.success && response.data.user) {
        user.value = response.data.user
        isLoggedIn.value = true
        return true
      } else {
        user.value = null
        isLoggedIn.value = false
        return false
      }
    } catch (error) {
      user.value = null
      isLoggedIn.value = false
      return false
    }
  }

  async function signup(userData) {
    isLoading.value = true
    try {
      const response = await api.post('/users/signup', userData)
      if (response.data.success) {
        return { success: true, message: response.data.message }
      } else {
        return { success: false, message: response.data.message }
      }
    } catch (error) {
      const message = error.response?.data?.message || '회원가입에 실패했습니다.'
      return { success: false, message }
    } finally {
      isLoading.value = false
    }
  }

  async function updateProfile(userData) {
    try {
      const response = await api.put('/users/profile/me', userData)
      user.value = response.data
      return { success: true, message: '프로필이 업데이트되었습니다.' }
    } catch (error) {
      const message = error.response?.data?.message || '프로필 업데이트에 실패했습니다.'
      return { success: false, message }
    }
  }

  return {
    // State
    user,
    isLoggedIn,
    isLoading,
    // Getters
    isAdmin,
    userId,
    username,
    nickname,
    // Actions
    login,
    logout,
    checkSession,
    signup,
    updateProfile
  }
})
