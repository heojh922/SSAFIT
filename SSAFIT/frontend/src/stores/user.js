import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '@/services/api'

export const useUserStore = defineStore('user', () => {
  // State
  const users = ref([])
  const currentUserProfile = ref(null)
  const isLoading = ref(false)
  const error = ref(null)

  // Actions
  async function fetchUsers() {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.getUsers()
      users.value = response.data
      return { success: true, data: response.data }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message }
    } finally {
      isLoading.value = false
    }
  }

  async function fetchUserByUsername(username) {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.getUser(username)
      currentUserProfile.value = response.data
      return { success: true, data: response.data }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message }
    } finally {
      isLoading.value = false
    }
  }

  async function updateUser(username, userData) {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.updateUserByUsername(username, userData)
      
      // API 응늵에서 data 추출
      const updatedUser = response.data.data
      
      // Update in users list
      const index = users.value.findIndex(u => u.username === username)
      if (index !== -1) {
        users.value[index] = updatedUser
      }
      
      // Update current profile if it's the same user
      if (currentUserProfile.value?.username === username) {
        currentUserProfile.value = updatedUser
      }
      
      return { success: true, data: updatedUser, message: response.data.message || '회원 정보가 업데이트되었습니다.' }
    } catch (err) {
      const message = err.response?.data?.message || err.message || '회원 정보 업데이트에 실패했습니다.'
      error.value = message
      return { success: false, message }
    } finally {
      isLoading.value = false
    }
  }

  async function deleteUser(username) {
    // 관리자 계정 삭제 방지
    if (username === 'admin') {
      return { 
        success: false, 
        message: '관리자 계정은 삭제할 수 없습니다.' 
      }
    }

    isLoading.value = true
    error.value = null
    try {
      await api.deleteUser(username)
      users.value = users.value.filter(u => u.username !== username)
      
      if (currentUserProfile.value?.username === username) {
        currentUserProfile.value = null
      }
      
      return { success: true, message: '회원이 삭제되었습니다.' }
    } catch (err) {
      const message = err.response?.data?.message || err.message || '회원 삭제에 실패했습니다.'
      error.value = message
      return { success: false, message }
    } finally {
      isLoading.value = false
    }
  }

  async function fetchUserSchedules(username) {
    try {
      const response = await api.getUserSchedules(username)
      return { success: true, data: response.data }
    } catch (err) {
      return { success: false, message: err.message }
    }
  }

  function clearCurrentUserProfile() {
    currentUserProfile.value = null
  }

  return {
    // State
    users,
    currentUserProfile,
    isLoading,
    error,
    // Actions
    fetchUsers,
    fetchUserByUsername,
    updateUser,
    deleteUser,
    fetchUserSchedules,
    clearCurrentUserProfile
  }
})
