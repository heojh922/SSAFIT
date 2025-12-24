import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '@/services/api'

export const useVideoStore = defineStore('video', () => {
  // State
  const videos = ref([])
  const currentVideo = ref(null)
  const isLoading = ref(false)
  const error = ref(null)
  const filters = ref({
    part: '',
    keyword: '',
    sortBy: 'latest' // latest, popular
  })

  // Actions
  async function fetchVideos() {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.getVideos()
      videos.value = response.data
      return { success: true, data: response.data }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message }
    } finally {
      isLoading.value = false
    }
  }

  async function fetchVideoById(id) {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.getVideo(id)
      currentVideo.value = response.data
      return { success: true, data: response.data }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message }
    } finally {
      isLoading.value = false
    }
  }

  async function fetchVideosByPart(part) {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.getVideosByPart(part)
      videos.value = response.data
      filters.value.part = part
      return { success: true, data: response.data }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message }
    } finally {
      isLoading.value = false
    }
  }

  async function searchVideos(keyword) {
    if (!keyword.trim()) {
      return fetchVideos()
    }
    
    isLoading.value = true
    error.value = null
    try {
      const response = await api.searchVideos(keyword)
      videos.value = response.data
      filters.value.keyword = keyword
      return { success: true, data: response.data }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message }
    } finally {
      isLoading.value = false
    }
  }

  async function fetchPopularVideos() {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.getPopularVideos()
      videos.value = response.data
      filters.value.sortBy = 'popular'
      return { success: true, data: response.data }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message }
    } finally {
      isLoading.value = false
    }
  }

  async function createVideo(videoData) {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.createVideo(videoData)
      videos.value.unshift(response.data)
      return { success: true, data: response.data }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message }
    } finally {
      isLoading.value = false
    }
  }

  async function updateVideo(id, videoData) {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.updateVideo(id, videoData)
      const index = videos.value.findIndex(v => v.id === id)
      if (index !== -1) {
        videos.value[index] = response.data
      }
      if (currentVideo.value?.id === id) {
        currentVideo.value = response.data
      }
      return { success: true, data: response.data }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message }
    } finally {
      isLoading.value = false
    }
  }

  async function deleteVideo(id) {
    isLoading.value = true
    error.value = null
    try {
      await api.deleteVideo(id)
      videos.value = videos.value.filter(v => v.id !== id)
      if (currentVideo.value?.id === id) {
        currentVideo.value = null
      }
      return { success: true }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message }
    } finally {
      isLoading.value = false
    }
  }

  function clearFilters() {
    filters.value = {
      part: '',
      keyword: '',
      sortBy: 'latest'
    }
  }

  function clearCurrentVideo() {
    currentVideo.value = null
  }

  return {
    // State
    videos,
    currentVideo,
    isLoading,
    error,
    filters,
    // Actions
    fetchVideos,
    fetchVideoById,
    fetchVideosByPart,
    searchVideos,
    fetchPopularVideos,
    createVideo,
    updateVideo,
    deleteVideo,
    clearFilters,
    clearCurrentVideo
  }
})
