<template>
  <div class="review-management container py-5">
    <!-- Header Section -->
    <div class="text-center mb-5">
      <span class="badge rounded-pill bg-white text-primary mb-3 shadow-sm px-3 py-2 fw-bold">My Reviews</span>
      <h1 class="display-5 fw-bold mb-3">리뷰 관리</h1>
      <p class="text-sub lead">내가 작성한 리뷰를 확인하고 관리하세요.</p>
    </div>

    <div v-if="!isLoggedIn" class="text-center py-5">
      <div class="alert alert-light border-0 shadow-sm rounded-4 d-inline-block p-5">
        <h5 class="fw-bold mb-3">로그인이 필요합니다</h5>
        <p class="text-muted mb-4">리뷰를 관리하려면 먼저 로그인해주세요.</p>
        <router-link :to="{ path: '/auth', query: { redirect: '/reviews' } }" class="btn btn-primary btn-lg rounded-pill px-5">
          로그인하기
        </router-link>
      </div>
    </div>

    <div v-else>
      <!-- 내 리뷰 목록 -->
      <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
        <div class="card-body p-4">
          <div class="d-flex justify-content-between align-items-center mb-4">
            <h5 class="fw-bold mb-0">
              <i class="bi bi-chat-square-quote me-2 text-primary"></i>
              내가 작성한 리뷰 <span class="badge bg-light text-primary rounded-pill ms-2">{{ myReviews.length }}</span>
            </h5>
          </div>

          <div v-if="loading" class="text-center py-5">
            <div class="spinner-border text-primary" role="status">
              <span class="visually-hidden">Loading...</span>
            </div>
            <p class="mt-3 text-muted">리뷰를 불러오는 중...</p>
          </div>

          <div v-else-if="myReviews.length === 0" class="text-center py-5">
            <div class="mb-3 opacity-50 display-1">📝</div>
            <h5 class="fw-bold text-muted">작성한 리뷰가 없습니다.</h5>
            <p class="text-muted mb-4">운동 영상을 보고 첫 리뷰를 작성해보세요!</p>
            <router-link to="/videos" class="btn btn-primary rounded-pill px-4">영상 보러가기</router-link>
          </div>

          <div v-else class="review-list">
            <div 
              v-for="review in myReviews" 
              :key="review.id" 
              class="review-item card border-0 bg-light rounded-4 mb-3 p-3 hover-shadow transition-all"
              @click="goToVideo(review.videoId)">
              <div class="row g-0 align-items-center">
                <!-- 썸네일 -->
                <div class="col-md-3 col-lg-2 mb-3 mb-md-0">
                  <div class="thumbnail-wrapper rounded-3 overflow-hidden position-relative ratio ratio-16x9">
                    <img 
                      :src="review.thumbnailUrl || 'https://via.placeholder.com/160x90'" 
                      :alt="review.videoTitle"
                      class="thumbnail object-fit-cover w-100 h-100">
                    <div class="play-overlay position-absolute top-0 start-0 w-100 h-100 d-flex align-items-center justify-content-center bg-dark bg-opacity-25 opacity-0 hover-opacity-100 transition-all">
                      <i class="bi bi-play-circle-fill text-white display-6"></i>
                    </div>
                  </div>
                </div>
                
                <!-- 리뷰 내용 -->
                <div class="col-md-7 col-lg-8 px-md-4">
                  <h6 class="fw-bold mb-2 text-truncate">{{ review.videoTitle || '영상 제목' }}</h6>
                  
                  <div class="rating mb-2 text-warning">
                    <i v-for="star in 5" :key="star" 
                       class="bi" 
                       :class="star <= review.rating ? 'bi-star-fill' : 'bi-star'"></i>
                    <span class="text-muted ms-2 small fw-medium text-dark">({{ review.rating }}점)</span>
                  </div>
                  
                  <p class="review-text text-muted mb-2 text-truncate-2">{{ review.content }}</p>
                  
                  <div class="review-meta text-muted x-small">
                    <i class="bi bi-clock me-1"></i> {{ formatDate(review.createdAt) }}
                    <span v-if="review.updatedAt && review.updatedAt !== review.createdAt" class="ms-2">
                      (수정됨)
                    </span>
                  </div>
                </div>

                <!-- 액션 버튼 -->
                <div class="col-md-2 col-lg-2 mt-3 mt-md-0 text-end">
                  <div class="d-grid gap-2 d-md-flex justify-content-md-end">
                    <button @click.stop="editReview(review)" class="btn btn-white border shadow-sm rounded-pill btn-sm px-3 hover-primary">
                      <i class="bi bi-pencil me-1"></i> 수정
                    </button>
                    <button @click.stop="deleteReview(review.id)" class="btn btn-white border shadow-sm rounded-pill btn-sm px-3 hover-danger">
                      <i class="bi bi-trash me-1"></i> 삭제
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 리뷰 수정 모달 -->
      <div v-if="editingReview" class="modal-backdrop-custom">
        <div class="modal-dialog modal-dialog-centered custom-modal-width">
          <div class="modal-content border-0 shadow-lg rounded-4">
            <div class="modal-header border-0 p-4 pb-0">
              <h5 class="modal-title fw-bold">✏️ 리뷰 수정</h5>
              <button type="button" class="btn-close" @click="cancelEdit"></button>
            </div>
            <div class="modal-body p-4">
              <div class="mb-4">
                <label class="form-label fw-bold text-muted small">영상 제목</label>
                <div class="p-3 bg-light rounded-3 fw-bold text-dark">
                  {{ editingReview.videoTitle }}
                </div>
              </div>
              
              <div class="mb-4">
                <label class="form-label fw-bold text-muted small">평점</label>
                <div class="star-rating-edit d-flex gap-2 fs-3 text-warning cursor-pointer">
                  <i v-for="star in 5" :key="star" 
                     class="bi" 
                     :class="star <= editingReview.rating ? 'bi-star-fill' : 'bi-star'"
                     @click="editingReview.rating = star"></i>
                </div>
              </div>
              
              <div class="mb-4">
                <label class="form-label fw-bold text-muted small">리뷰 내용</label>
                <textarea v-model="editingReview.content" 
                          class="form-control bg-light border-0 rounded-3 p-3" 
                          rows="5" 
                          placeholder="리뷰를 작성해주세요"></textarea>
              </div>
            </div>
            <div class="modal-footer border-0 pt-0 px-4 pb-4">
              <button @click="cancelEdit" class="btn btn-light rounded-pill px-4">취소</button>
              <button @click="saveEdit" class="btn btn-primary rounded-pill px-4">저장하기</button>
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
  max-width: 1000px;
}

.text-sub {
  color: #6c757d;
  font-weight: 400;
}

.hover-shadow:hover {
  box-shadow: 0 .5rem 1rem rgba(0,0,0,.08) !important;
  transform: translateY(-2px);
}

.transition-all {
  transition: all 0.3s ease;
}

.hover-opacity-100:hover {
  opacity: 1 !important;
}

.hover-primary:hover {
  background-color: var(--primary-color, #0d6efd) !important;
  color: white !important;
  border-color: var(--primary-color, #0d6efd) !important;
}

.hover-danger:hover {
  background-color: #dc3545 !important;
  color: white !important;
  border-color: #dc3545 !important;
}

.text-truncate-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.x-small {
  font-size: 0.75rem;
}

.cursor-pointer {
  cursor: pointer;
}

/* Modal Styles */
.modal-backdrop-custom {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 1050;
  display: flex;
  justify-content: center;
  align-items: center;
}

.custom-modal-width {
  max-width: 600px;
  width: 90%;
}
</style>
