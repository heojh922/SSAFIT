<template>
  <div class="container py-4 settings-container">
    <!-- Header Section -->
    <div class="mb-4">
      <h2 class="fw-bold mb-1">설정 및 활동</h2>
      <p class="text-muted mb-0">개인정보를 수정하고 내 활동 내역을 확인합니다.</p>
    </div>

    <div v-if="profile" class="row g-4">
      <!-- Left Column: Profile Edit -->
      <div class="col-lg-7">
        <div class="card border-0 shadow-sm rounded-4 overflow-hidden h-100">
          <div class="card-header bg-white border-0 pt-4 px-4 pb-0">
            <h5 class="fw-bold mb-0 text-primary">
              <i class="bi bi-person-gear me-2"></i>개인정보 수정
            </h5>
          </div>
          <div class="card-body p-4">
            <div class="row g-3">
              <!-- Read-only ID -->
              <div class="col-12">
                <label class="form-label fw-medium text-secondary small">아이디</label>
                <input type="text" class="form-control bg-light border-0 text-muted" :value="profile.username" disabled>
              </div>

              <!-- Basic Info -->
              <div class="col-md-6">
                <label class="form-label fw-medium text-secondary small">닉네임</label>
                <input v-model="editForm.nickname" type="text" class="form-control bg-light border-0 focus-ring">
              </div>
              <div class="col-md-6">
                <label class="form-label fw-medium text-secondary small">이메일</label>
                <input v-model="editForm.email" type="email" class="form-control bg-light border-0 focus-ring">
              </div>
              <div class="col-md-6">
                <label class="form-label fw-medium text-secondary small">전화번호</label>
                <input v-model="editForm.phone" type="text" class="form-control bg-light border-0 focus-ring">
              </div>
              <div class="col-md-6">
                <label class="form-label fw-medium text-secondary small">거주지</label>
                <input v-model="editForm.location" type="text" class="form-control bg-light border-0 focus-ring" placeholder="예: 서울">
              </div>

              <!-- Physical Info -->
              <div class="col-md-4">
                <label class="form-label fw-medium text-secondary small">나이</label>
                <input v-model.number="editForm.age" type="number" class="form-control bg-light border-0 focus-ring">
              </div>
              <div class="col-md-4">
                <label class="form-label fw-medium text-secondary small">성별</label>
                <select v-model="editForm.gender" class="form-select bg-light border-0 focus-ring">
                  <option value="">선택 안함</option>
                  <option value="남성">남성</option>
                  <option value="여성">여성</option>
                  <option value="기타">기타</option>
                </select>
              </div>
              <div class="col-md-4">
                <!-- Spacer or additional field -->
              </div>

              <div class="col-md-6">
                <label class="form-label fw-medium text-secondary small">신장 (cm)</label>
                <input v-model.number="editForm.height" type="number" class="form-control bg-light border-0 focus-ring" placeholder="170">
              </div>
              <div class="col-md-6">
                <label class="form-label fw-medium text-secondary small">체중 (kg)</label>
                <input v-model.number="editForm.weight" type="number" step="0.1" class="form-control bg-light border-0 focus-ring" placeholder="65.5">
              </div>

              <!-- BMI Calculator -->
              <div v-if="editForm.height && editForm.weight" class="col-12">
                <div class="p-3 bg-light rounded-3 d-flex align-items-center justify-content-between">
                  <div>
                    <span class="fw-bold text-dark me-2">BMI 지수</span>
                    <span class="text-muted small">체중(kg) ÷ (신장(m))²</span>
                  </div>
                  <div class="d-flex align-items-center">
                    <span class="fs-5 fw-bold me-2">{{ calculateBMI() }}</span>
                    <span class="badge rounded-pill px-3 py-2" :class="getBMIClass()">{{ getBMIStatus() }}</span>
                  </div>
                </div>
              </div>

              <!-- Interests -->
              <div class="col-12">
                <label class="form-label fw-medium text-secondary small">관심 운동 부위</label>
                <input v-model="editForm.interests" type="text" class="form-control bg-light border-0 focus-ring" placeholder="예: 복근, 등, 하체">
              </div>
              <div class="col-12">
                <label class="form-label fw-medium text-secondary small">선호하는 운동</label>
                <input v-model="editForm.favoriteExercise" type="text" class="form-control bg-light border-0 focus-ring" placeholder="예: 요가, 필라테스, 웨이트">
              </div>

              <div class="col-12">
                <hr class="my-4 text-muted opacity-25">
              </div>

              <!-- Password Change -->
              <div class="col-12">
                <label class="form-label fw-medium text-danger small">비밀번호 변경</label>
                <input v-model="editForm.password" type="password" class="form-control bg-light border-0 focus-ring" placeholder="변경시에만 입력하세요">
              </div>
            </div>

            <div class="d-flex justify-content-end gap-2 mt-4">
              <button class="btn btn-light rounded-pill px-4" @click="$router.push('/profile')">취소</button>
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
import { checkSession } from '../services/api'
import axios from 'axios'

export default {
  name: 'MySettings',
  data() {
    return {
      profile: null,
      editForm: {
        nickname: '',
        email: '',
        phone: '',
        interests: '',
        favoriteExercise: '',
        location: '',
        age: null,
        gender: '',
        height: null,
        weight: null,
        password: ''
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
        const response = await axios.get('/api/wishlist/my', { withCredentials: true })
        this.wishlistVideos = response.data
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
          gender: this.profile.gender || '',
          height: this.profile.height || null,
          weight: this.profile.weight || null,
          password: ''
        }
      } catch (error) {
        console.error('프로필 로드 실패:', error)
        if (error.response?.status === 401) {
          this.$router.push('/auth?redirect=/settings')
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
    async saveProfile() {
      try {
        const updateData = {
          nickname: this.editForm.nickname,
          email: this.editForm.email,
          phone: this.editForm.phone,
          interests: this.editForm.interests,
          favoriteExercise: this.editForm.favoriteExercise,
          location: this.editForm.location,
          age: this.editForm.age,
          gender: this.editForm.gender,
          height: this.editForm.height,
          weight: this.editForm.weight
        }
        
        // 비밀번호가 입력된 경우에만 포함
        if (this.editForm.password && this.editForm.password.trim() !== '') {
          updateData.password = this.editForm.password
        }
        
        const response = await axios.put('/api/users/profile/me', updateData, { withCredentials: true })
        this.profile = response.data
        this.editForm.password = ''
        alert('개인정보가 수정되었습니다.')
        this.$router.push('/profile')
      } catch (error) {
        console.error('프로필 수정 실패:', error)
        alert('프로필 수정 실패: ' + (error.response?.data?.message || error.message))
      }
    },
    goToVideo(videoId) {
      this.$router.push(`/videos/${videoId}`)
    },
    calculateBMI() {
      if (!this.editForm.height || !this.editForm.weight) return '-'
      const heightInMeters = this.editForm.height / 100
      const bmi = this.editForm.weight / (heightInMeters * heightInMeters)
      return bmi.toFixed(1)
    },
    getBMIClass() {
      const bmi = parseFloat(this.calculateBMI())
      if (isNaN(bmi)) return 'bg-secondary'
      if (bmi < 18.5) return 'bg-info'
      if (bmi < 23) return 'bg-success'
      if (bmi < 25) return 'bg-warning'
      return 'bg-danger'
    },
    getBMIStatus() {
      const bmi = parseFloat(this.calculateBMI())
      if (isNaN(bmi)) return '-'
      if (bmi < 18.5) return '저체중'
      if (bmi < 23) return '정상'
      if (bmi < 25) return '과체중'
      return '비만'
    }
  }
}
</script>

<style scoped>
.settings-container {
  max-width: 1200px;
}

.focus-ring:focus {
  box-shadow: 0 0 0 0.25rem rgba(13, 110, 253, 0.15);
  border-color: #86b7fe;
  background-color: #fff;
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

.list-item-hover {
  transition: background-color 0.2s ease;
}

.list-item-hover:hover {
  background-color: #f8f9fa;
}

.cursor-pointer {
  cursor: pointer;
}

.min-width-0 {
  min-width: 0;
}
</style>
