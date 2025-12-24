<template>
  <div class="review-management">
    <h2 class="mb-4">리뷰 관리</h2>

    <div v-if="!isLoggedIn" class="alert alert-warning">
      <h5>리뷰 관리 기능을 사용하려면 로그인이 필요합니다.</h5>
      <p class="mb-3">로그인 후 내가 작성한 리뷰를 확인하고 관리할 수 있습니다.</p>
      <router-link :to="{ path: '/auth', query: { redirect: '/reviews' } }" class="btn btn-primary">로그인하러 가기</router-link>
    </div>

    <div v-else>
      <!-- 내 리뷰 목록 -->
      <div class="card">
        <div class="card-header bg-primary text-white">
          <h5 class="mb-0">내가 작성한 리뷰 ({{ myReviews.length }}개)</h5>
        </div>
        <div class="card-body">
          <div v-if="loading" class="text-center py-5">
            <div class="spinner-border text-primary" role="status">
              <span class="visually-hidden">Loading...</span>
            </div>
            <p class="mt-2 text-muted">리뷰를 불러오는 중...</p>
          </div>

          <div v-else-if="myReviews.length === 0" class="text-center py-5">
            <div class="mb-3" style="font-size: 3rem;">📝</div>
            <h5 class="text-muted">작성한 리뷰가 없습니다.</h5>
            <p class="text-muted">운동 영상을 보고 첫 리뷰를 작성해보세요!</p>
            <router-link to="/videos" class="btn btn-primary mt-3">영상 보러가기 →</router-link>
          </div>

          <div v-else class="review-list">
            <div 
              v-for="review in myReviews" 
              :key="review.id" 
              @click="goToVideo(review.videoId)"
              class="review-item d-flex border rounded p-3 mb-3">
              <!-- 썸네일 -->
              <div class="thumbnail-wrapper me-3">
                <img 
                  :src="review.thumbnailUrl || 'https://via.placeholder.com/160x90'" 
                  :alt="review.videoTitle"
                  class="thumbnail">
                <div class="play-overlay">
                  <span class="play-icon">▶</span>
                </div>
              </div>
              
              <!-- 리뷰 내용 -->
              <div class="review-content flex-grow-1">
                <h6 class="video-title mb-2">
                  <strong>{{ review.videoTitle || '영상 제목' }}</strong>
                </h6>
                
                <div class="rating mb-2">
                  <span v-for="star in 5" :key="star" class="star">
                    {{ star <= review.rating ? '⭐' : '☆' }}
                  </span>
                  <span class="text-muted ms-2">({{ review.rating }}점)</span>
                </div>
                
                <p class="review-text mb-2">{{ review.content }}</p>
                
                <div class="review-meta text-muted">
                  <small>
                    <span class="me-3">📅 {{ formatDate(review.createdAt) }}</span>
                    <span v-if="review.updatedAt && review.updatedAt !== review.createdAt">
                      (수정됨: {{ formatDate(review.updatedAt) }})
                    </span>
                  </small>
                </div>
              </div>

              <!-- 액션 버튼 -->
              <div class="action-buttons ms-3">
                <button @click.stop="editReview(review)" class="btn btn-sm btn-outline-primary mb-2 w-100">
                  ✏️ 수정
                </button>
                <button @click.stop="deleteReview(review.id)" class="btn btn-sm btn-outline-danger w-100">
                  🗑️ 삭제
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 리뷰 수정 모달 -->
      <div v-if="editingReview" class="modal-overlay" @click.self="cancelEdit">
        <div class="modal-content card shadow-lg">
          <div class="card-header bg-warning text-dark">
            <h5 class="mb-0">✏️ 리뷰 수정</h5>
          </div>
          <div class="card-body bg-white">
            <div class="mb-3">
              <label class="form-label fw-bold">영상 제목</label>
              <p class="form-control-plaintext bg-light p-2 rounded"><strong>{{ editingReview.videoTitle }}</strong></p>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">평점</label>
              <div class="star-rating-edit">
                <span v-for="star in 5" :key="star" 
                      @click="editingReview.rating = star"
                      class="star-input"
                      :class="{ active: star <= editingReview.rating }">
                  {{ star <= editingReview.rating ? '⭐' : '☆' }}
                </span>
              </div>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">리뷰 내용</label>
              <textarea v-model="editingReview.content" 
                        class="form-control" 
                        rows="5" 
                        placeholder="리뷰를 작성해주세요"></textarea>
            </div>
            <div class="d-flex gap-2">
              <button @click="saveEdit" class="btn btn-success flex-grow-1">✅ 저장</button>
              <button @click="cancelEdit" class="btn btn-secondary flex-grow-1">❌ 취소</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../services/api'

export default {
  name: 'ReviewManagement',
  data() {
    return {
      isLoggedIn: false,
      currentUser: null,
      myReviews: [],
      loading: false,
      editingReview: null
    }
  },
  async mounted() {
    await this.checkLoginStatus()
    if (this.isLoggedIn) {
      await this.loadReviews()
    }
  },
  methods: {
    async checkLoginStatus() {
      try {
        const response = await api.checkSession()
        console.log('Session response:', response.data)
        if (response.data && response.data.success && response.data.user) {
          this.isLoggedIn = true
          this.currentUser = response.data.user
        } else {
          this.isLoggedIn = false
          this.currentUser = null
        }
      } catch (error) {
        console.error('Session check error:', error)
        this.isLoggedIn = false
        this.currentUser = null
      }
    },
    async loadReviews() {
      this.loading = true
      try {
        // 모든 리뷰 로드
        const allReviewsResponse = await api.get('/reviews')
        const allReviewsData = allReviewsResponse.data
        
        // 현재 사용자의 리뷰만 필터링
        this.myReviews = allReviewsData.filter(review => 
          review.userId === this.currentUser.id
        )
        
        // 각 리뷰에 대한 비디오 정보 로드
        for (let review of this.myReviews) {
          try {
            const videoResponse = await api.get(`/videos/${review.videoId}`)
            review.videoTitle = videoResponse.data.title
            review.thumbnailUrl = videoResponse.data.thumbnailUrl
          } catch (error) {
            console.error('비디오 정보 로드 실패:', error)
            review.videoTitle = '알 수 없는 영상'
            review.thumbnailUrl = null
          }
        }
        
        // 최신순으로 정렬
        this.myReviews.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
      } catch (error) {
        console.error('리뷰 로드 실패:', error)
        alert('리뷰를 불러오는데 실패했습니다.')
      } finally {
        this.loading = false
      }
    },
    goToVideo(videoId) {
      this.$router.push(`/videos/${videoId}`)
    },
    editReview(review) {
      this.editingReview = { ...review }
    },
    async saveEdit() {
      try {
        await api.put(`/reviews/${this.editingReview.id}`, {
          content: this.editingReview.content,
          rating: this.editingReview.rating
        })
        alert('리뷰가 수정되었습니다.')
        this.editingReview = null
        await this.loadReviews()
      } catch (error) {
        alert('리뷰 수정에 실패했습니다: ' + (error.response?.data?.message || error.message))
      }
    },
    cancelEdit() {
      this.editingReview = null
    },
    async deleteReview(reviewId) {
      if (!confirm('정말로 이 리뷰를 삭제하시겠습니까?')) {
        return
      }
      try {
        await api.delete(`/reviews/${reviewId}`)
        alert('리뷰가 삭제되었습니다.')
        await this.loadReviews()
      } catch (error) {
        alert('리뷰 삭제에 실패했습니다: ' + (error.response?.data?.message || error.message))
      }
    },
    formatDate(dateString) {
      if (!dateString) return ''
      const date = new Date(dateString)
      const now = new Date()
      const diffTime = Math.abs(now - date)
      const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))
      
      if (diffDays === 0) {
        const diffHours = Math.floor(diffTime / (1000 * 60 * 60))
        if (diffHours === 0) {
          const diffMinutes = Math.floor(diffTime / (1000 * 60))
          return diffMinutes <= 1 ? '방금 전' : `${diffMinutes}분 전`
        }
        return `${diffHours}시간 전`
      } else if (diffDays === 1) {
        return '어제'
      } else if (diffDays < 7) {
        return `${diffDays}일 전`
      } else {
        return date.toLocaleDateString('ko-KR', {
          year: 'numeric',
          month: 'long',
          day: 'numeric'
        })
      }
    }
  }
}
</script>

<style scoped>
.review-management {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.review-list {
  max-height: none;
}

.review-item {
  transition: all 0.3s ease;
  cursor: pointer;
  background-color: #f8f9fa;
}

.review-item:hover {
  background-color: #e9ecef;
  transform: translateX(5px);
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.thumbnail-wrapper {
  position: relative;
  width: 200px;
  height: 112px;
  flex-shrink: 0;
  overflow: hidden;
  border-radius: 8px;
  background-color: #000;
}

.thumbnail {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.play-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.review-item:hover .play-overlay {
  opacity: 1;
}

.play-icon {
  color: white;
  font-size: 2rem;
  text-shadow: 0 2px 4px rgba(0,0,0,0.5);
}

.review-content {
  min-width: 0;
}

.video-title {
  color: #1a1a1a;
  font-size: 1.1rem;
  margin: 0;
}

.rating {
  font-size: 1rem;
}

.star {
  color: #ffc107;
}

.review-text {
  color: #495057;
  line-height: 1.6;
  word-break: break-word;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.review-meta {
  font-size: 0.875rem;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  min-width: 80px;
}

.action-buttons button {
  white-space: nowrap;
}

.star-input {
  font-size: 1.8rem;
  cursor: pointer;
  margin: 0 5px;
  transition: transform 0.2s;
  color: #ddd;
}

.star-input:hover {
  transform: scale(1.2);
}

.star-input.active {
  color: #ffc107;
}

.star-rating-edit {
  padding: 10px;
  background-color: #f8f9fa;
  border-radius: 8px;
  display: inline-block;
}

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  animation: fadeIn 0.2s;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.modal-content {
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  animation: slideUp 0.3s;
  border: 3px solid #ffc107;
}

.modal-content .card-body {
  background-color: #ffffff !important;
}

@keyframes slideUp {
  from { 
    opacity: 0;
    transform: translateY(50px);
  }
  to { 
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 768px) {
  .thumbnail-wrapper {
    width: 120px;
    height: 67px;
  }
  
  .review-item {
    flex-direction: column;
  }
  
  .action-buttons {
    flex-direction: row;
    width: 100%;
    margin-top: 10px;
  }
  
  .action-buttons button {
    flex: 1;
  }
}
</style>
