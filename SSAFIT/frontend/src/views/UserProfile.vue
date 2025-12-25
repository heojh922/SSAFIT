<template>
  <div class="container py-4 profile-container">
    <!-- Header Section -->
    <div class="mb-4">
      <h2 class="fw-bold mb-1">회원 정보</h2>
      <p class="text-muted mb-0">회원님의 프로필 정보와 활동 내역을 확인합니다.</p>
    </div>

    <div v-if="profile" class="row g-4">
      <!-- Left Column: Profile Info -->
      <div class="col-lg-7">
        <div class="card border-0 shadow-sm rounded-4 overflow-hidden h-100">
          <div class="card-header bg-white border-0 pt-4 px-4 pb-0 d-flex justify-content-between align-items-center">
            <h5 class="fw-bold mb-0 text-primary">
              <i class="bi bi-person-badge me-2"></i>기본 정보
            </h5>
            <button v-if="!isEditing" @click="startEdit" class="btn btn-sm btn-outline-primary rounded-pill px-3">
              <i class="bi bi-pencil-square me-1"></i>수정
            </button>
          </div>
          <div class="card-body p-4">
            <div class="row g-3">
              <!-- Read-only ID -->
              <div class="col-12">
                <label class="form-label fw-medium text-secondary small">아이디</label>
                <div class="p-2 bg-light rounded-3 text-muted">{{ profile.username }}</div>
              </div>

              <!-- Basic Info -->
              <div class="col-md-6">
                <label class="form-label fw-medium text-secondary small">닉네임</label>
                <input v-if="isEditing" v-model="editForm.nickname" type="text" class="form-control bg-white border focus-ring">
                <div v-else class="p-2 bg-light rounded-3">{{ profile.nickname || '-' }}</div>
              </div>
              <div class="col-md-6">
                <label class="form-label fw-medium text-secondary small">이메일</label>
                <input v-if="isEditing" v-model="editForm.email" type="email" class="form-control bg-white border focus-ring">
                <div v-else class="p-2 bg-light rounded-3">{{ profile.email || '-' }}</div>
              </div>
              <div class="col-md-6">
                <label class="form-label fw-medium text-secondary small">전화번호</label>
                <input v-if="isEditing" v-model="editForm.phone" type="text" class="form-control bg-white border focus-ring">
                <div v-else class="p-2 bg-light rounded-3">{{ profile.phone || '-' }}</div>
              </div>
              <div class="col-md-6">
                <label class="form-label fw-medium text-secondary small">거주지</label>
                <input v-if="isEditing" v-model="editForm.location" type="text" class="form-control bg-white border focus-ring" placeholder="예: 서울">
                <div v-else class="p-2 bg-light rounded-3">{{ profile.location || '-' }}</div>
              </div>

              <!-- Physical Info -->
              <div class="col-md-4">
                <label class="form-label fw-medium text-secondary small">나이</label>
                <input v-if="isEditing" v-model.number="editForm.age" type="number" class="form-control bg-white border focus-ring">
                <div v-else class="p-2 bg-light rounded-3">{{ profile.age ? profile.age + '세' : '-' }}</div>
              </div>
              <div class="col-md-4">
                <label class="form-label fw-medium text-secondary small">성별</label>
                <select v-if="isEditing" v-model="editForm.gender" class="form-select bg-white border focus-ring">
                  <option value="">선택 안함</option>
                  <option value="남성">남성</option>
                  <option value="여성">여성</option>
                  <option value="기타">기타</option>
                </select>
                <div v-else class="p-2 bg-light rounded-3">{{ profile.gender || '-' }}</div>
              </div>
              <div class="col-md-4">
                <!-- Spacer -->
              </div>

              <!-- Interests -->
              <div class="col-12">
                <label class="form-label fw-medium text-secondary small">관심 운동 부위</label>
                <input v-if="isEditing" v-model="editForm.interests" type="text" class="form-control bg-white border focus-ring" placeholder="예: 복근, 등, 하체">
                <div v-else class="p-2 bg-light rounded-3">{{ profile.interests || '-' }}</div>
              </div>
              <div class="col-12">
                <label class="form-label fw-medium text-secondary small">선호하는 운동</label>
                <input v-if="isEditing" v-model="editForm.favoriteExercise" type="text" class="form-control bg-white border focus-ring" placeholder="예: 요가, 필라테스, 웨이트">
                <div v-else class="p-2 bg-light rounded-3">{{ profile.favoriteExercise || '-' }}</div>
              </div>
            </div>

            <div v-if="isEditing" class="d-flex justify-content-end gap-2 mt-4 pt-3 border-top">
              <button class="btn btn-light rounded-pill px-4" @click="cancelEdit">취소</button>
              <button class="btn btn-primary rounded-pill px-4 shadow-sm" @click="saveProfile">저장하기</button>
            </div>
          </div>
        </div>
      </div>

      <!-- Right Column: Activity History -->
      <div class="col-lg-5">
        <div class="d-flex flex-column gap-4 h-100">
          
          <!-- Uploaded Videos -->
          <div class="card border-0 shadow-sm rounded-4 overflow-hidden flex-fill">
            <div class="card-header bg-white border-0 pt-4 px-4 pb-2 d-flex justify-content-between align-items-center">
              <h6 class="fw-bold mb-0 text-success">
                <i class="bi bi-camera-video me-2"></i>업로드한 영상
              </h6>
              <span class="badge bg-success-subtle text-success rounded-pill">{{ userVideos.length }}</span>
            </div>
            <div class="card-body p-3 scrollable-list">
              <div v-if="userVideos.length === 0" class="text-center py-5 text-muted small">
                업로드한 영상이 없습니다.
              </div>
              <div v-else class="d-flex flex-column gap-2">
                <div v-for="video in userVideos" :key="video.id" 
                     class="card border shadow-sm rounded-3 p-3 hover-shadow cursor-pointer transition-all"
                     @click="goToVideo(video.id)">
                  <div class="d-flex align-items-center">
                    <div class="thumbnail-box me-3 rounded-3 overflow-hidden flex-shrink-0">
                      <img :src="video.thumbnailUrl || `https://img.youtube.com/vi/${video.youtubeId}/default.jpg`"
                           alt="썸네일" class="w-100 h-100 object-fit-cover">
                    </div>
                    <div class="min-width-0">
                      <div class="fw-medium text-truncate mb-1">{{ video.title }}</div>
                      <small class="text-muted d-block">{{ video.bodyPart }}</small>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- My Reviews -->
          <div class="card border-0 shadow-sm rounded-4 overflow-hidden flex-fill">
            <div class="card-header bg-white border-0 pt-4 px-4 pb-2 d-flex justify-content-between align-items-center">
              <h6 class="fw-bold mb-0 text-info">
                <i class="bi bi-chat-square-text me-2"></i>작성한 리뷰
              </h6>
              <span class="badge bg-info-subtle text-info rounded-pill">{{ userReviews.length }}</span>
            </div>
            <div class="card-body p-3 scrollable-list">
              <div v-if="userReviews.length === 0" class="text-center py-5 text-muted small">
                작성한 리뷰가 없습니다.
              </div>
              <div v-else class="d-flex flex-column gap-2">
                <div v-for="review in userReviews" :key="review.id" 
                     class="card border shadow-sm rounded-3 p-3 hover-shadow cursor-pointer transition-all"
                     @click="goToVideo(review.videoId)">
                  <div class="d-flex align-items-center">
                    <div class="thumbnail-box me-3 rounded-3 overflow-hidden flex-shrink-0">
                      <img :src="review.thumbnailUrl || `https://img.youtube.com/vi/${review.youtubeId}/default.jpg`"
                           alt="썸네일" class="w-100 h-100 object-fit-cover">
                    </div>
                    <div class="min-width-0 flex-grow-1">
                      <div class="d-flex align-items-center mb-1">
                        <i class="bi bi-star-fill text-warning small me-1"></i>
                        <span class="fw-bold small me-2">{{ review.rating }}</span>
                        <small class="text-muted text-truncate">{{ review.videoTitle }}</small>
                      </div>
                      <div class="text-secondary small text-truncate">{{ review.content }}</div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <!-- Wishlist -->
          <div class="card border-0 shadow-sm rounded-4 overflow-hidden flex-fill">
            <div class="card-header bg-white border-0 pt-4 px-4 pb-2 d-flex justify-content-between align-items-center">
              <h6 class="fw-bold mb-0 text-warning">
                <i class="bi bi-heart-fill me-2"></i>찜한 영상
              </h6>
              <span class="badge bg-warning-subtle text-warning-emphasis rounded-pill">{{ wishlistVideos.length }}</span>
            </div>
            <div class="card-body p-3 scrollable-list">
              <div v-if="wishlistVideos.length === 0" class="text-center py-5 text-muted small">
                찜한 영상이 없습니다.
              </div>
              <div v-else class="d-flex flex-column gap-2">
                <div v-for="video in wishlistVideos" :key="video.id" 
                     class="card border shadow-sm rounded-3 p-3 hover-shadow cursor-pointer transition-all"
                     @click="goToVideo(video.id)">
                  <div class="d-flex align-items-center">
                    <div class="thumbnail-box me-3 rounded-3 overflow-hidden flex-shrink-0">
                      <img :src="video.thumbnailUrl || `https://img.youtube.com/vi/${video.youtubeId}/default.jpg`"
                           alt="썸네일" class="w-100 h-100 object-fit-cover">
                    </div>
                    <div class="min-width-0">
                      <div class="fw-medium text-truncate mb-1">{{ video.title }}</div>
                      <small class="text-muted">{{ video.channelName }}</small>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'UserProfile',
  data() {
    return {
      profile: null,
      isEditing: false,
      editForm: {
        nickname: '',
        email: '',
        phone: '',
        interests: '',
        favoriteExercise: '',
        location: '',
        age: null,
        gender: ''
      },
      userVideos: [],
      userReviews: [],
      wishlistVideos: []
    }
  },
  async mounted() {
    await this.loadProfile()
    await this.loadUserVideos()
    await this.loadUserReviews()
    await this.loadWishlist()
  },
  methods: {
    async loadWishlist() {
      try {
        const sessionResponse = await axios.get('/api/users/session')
        const currentUser = sessionResponse.data.user
        
        if (currentUser && this.profile && currentUser.id === this.profile.id) {
          const response = await axios.get('/api/wishlist/my', { withCredentials: true })
          this.wishlistVideos = response.data
        }
      } catch (error) {
        console.error('찜한 영상 목록 로드 실패:', error)
      }
    },
    async loadProfile() {
      try {
        const response = await axios.get('/api/users/profile/me', { withCredentials: true })
        this.profile = response.data
        this.editForm = {
          nickname: this.profile.nickname || '',
          email: this.profile.email || '',
          phone: this.profile.phone || '',
          interests: this.profile.interests || '',
          favoriteExercise: this.profile.favoriteExercise || '',
          location: this.profile.location || '',
          age: this.profile.age || null,
          gender: this.profile.gender || ''
        }
      } catch (error) {
        console.error('프로필 로드 실패:', error)
        if (error.response?.status === 401) {
          this.$router.push('/auth?redirect=/profile')
        }
      }
    },
    async loadUserVideos() {
      try {
        const response = await axios.get('/api/videos', { withCredentials: true })
        if (this.profile) {
          this.userVideos = response.data.filter(v => v.userId === this.profile.id)
        }
      } catch (error) {
        console.error('내 영상 목록 로드 실패:', error)
      }
    },
    async loadUserReviews() {
      try {
        const reviewsResponse = await axios.get('/api/reviews', { withCredentials: true })
        const videosResponse = await axios.get('/api/videos', { withCredentials: true })
        
        if (this.profile) {
          const myReviews = reviewsResponse.data.filter(r => r.userId === this.profile.id)
          this.userReviews = myReviews.map(review => {
            const video = videosResponse.data.find(v => v.id === review.videoId)
            return {
              ...review,
              videoTitle: video?.title || '제목 없음',
              youtubeId: video?.youtubeId,
              thumbnailUrl: video?.thumbnailUrl
            }
          })
        }
      } catch (error) {
        console.error('내 리뷰 목록 로드 실패:', error)
      }
    },
    startEdit() {
      this.isEditing = true
    },
    cancelEdit() {
      this.isEditing = false
      this.editForm = {
        nickname: this.profile.nickname || '',
        email: this.profile.email || '',
        phone: this.profile.phone || '',
        interests: this.profile.interests || '',
        favoriteExercise: this.profile.favoriteExercise || '',
        location: this.profile.location || '',
        age: this.profile.age || null,
        gender: this.profile.gender || ''
      }
    },
    async saveProfile() {
      try {
        const response = await axios.put('/api/users/profile/me', this.editForm, { withCredentials: true })
        this.profile = response.data
        this.isEditing = false
        alert('프로필이 수정되었습니다.')
      } catch (error) {
        console.error('프로필 수정 실패:', error)
        alert('프로필 수정 실패: ' + (error.response?.data?.message || error.message))
      }
    },
    goToVideo(videoId) {
      this.$router.push(`/videos/${videoId}`)
    }
  }
}
</script>

<style scoped>
.profile-container {
  max-width: 1200px;
}

.focus-ring:focus {
  box-shadow: 0 0 0 0.25rem rgba(13, 110, 253, 0.15);
  border-color: #86b7fe;
}

.scrollable-list {
  max-height: 400px;
  overflow-y: auto;
}

.scrollable-list::-webkit-scrollbar {
  width: 6px;
}

.scrollable-list::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.scrollable-list::-webkit-scrollbar-thumb {
  background: #ddd;
  border-radius: 3px;
}

.scrollable-list::-webkit-scrollbar-thumb:hover {
  background: #ccc;
}

.thumbnail-box {
  width: 100px;
  height: 60px;
  background-color: #f8f9fa;
}

.object-fit-cover {
  object-fit: cover;
}

.hover-shadow:hover {
  box-shadow: 0 .5rem 1rem rgba(0,0,0,.08) !important;
  transform: translateY(-2px);
}

.transition-all {
  transition: all 0.2s ease;
}

.cursor-pointer {
  cursor: pointer;
}

.min-width-0 {
  min-width: 0;
}
</style>
