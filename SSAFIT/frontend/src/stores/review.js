import { defineStore } from 'pinia'
import { ref } from 'vue'
import api from '@/services/api'

export const useReviewStore = defineStore('review', () => {
  // State
  const reviews = ref([])
  const videoReviews = ref([])
  const currentReview = ref(null)
  const isLoading = ref(false)
  const error = ref(null)

  // Actions
  async function fetchReviews() {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.getReviews()
      reviews.value = response.data
      return { success: true, data: response.data }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message }
    } finally {
      isLoading.value = false
    }
  }

  async function fetchReviewsByVideoId(videoId) {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.getReviewsByVideoId(videoId)
      videoReviews.value = response.data
      return { success: true, data: response.data }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message }
    } finally {
      isLoading.value = false
    }
  }

  async function createReview(reviewData) {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.createReview(reviewData)
      reviews.value.unshift(response.data)
      if (reviewData.videoId) {
        videoReviews.value.unshift(response.data)
      }
      return { success: true, data: response.data, message: '리뷰가 작성되었습니다.' }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message || '리뷰 작성에 실패했습니다.' }
    } finally {
      isLoading.value = false
    }
  }

  async function updateReview(id, reviewData) {
    isLoading.value = true
    error.value = null
    try {
      const response = await api.updateReview(id, reviewData)
      
      // Update in reviews list
      const reviewIndex = reviews.value.findIndex(r => r.id === id)
      if (reviewIndex !== -1) {
        reviews.value[reviewIndex] = response.data
      }
      
      // Update in videoReviews list
      const videoReviewIndex = videoReviews.value.findIndex(r => r.id === id)
      if (videoReviewIndex !== -1) {
        videoReviews.value[videoReviewIndex] = response.data
      }
      
      return { success: true, data: response.data, message: '리뷰가 수정되었습니다.' }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message || '리뷰 수정에 실패했습니다.' }
    } finally {
      isLoading.value = false
    }
  }

  async function deleteReview(id) {
    isLoading.value = true
    error.value = null
    try {
      await api.deleteReview(id)
      reviews.value = reviews.value.filter(r => r.id !== id)
      videoReviews.value = videoReviews.value.filter(r => r.id !== id)
      return { success: true, message: '리뷰가 삭제되었습니다.' }
    } catch (err) {
      error.value = err.message
      return { success: false, message: err.message || '리뷰 삭제에 실패했습니다.' }
    } finally {
      isLoading.value = false
    }
  }

  function clearVideoReviews() {
    videoReviews.value = []
  }

  return {
    // State
    reviews,
    videoReviews,
    currentReview,
    isLoading,
    error,
    // Actions
    fetchReviews,
    fetchReviewsByVideoId,
    createReview,
    updateReview,
    deleteReview,
    clearVideoReviews
  }
})
