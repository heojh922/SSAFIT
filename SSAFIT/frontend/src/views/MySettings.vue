<template>
  <div class="container mt-4">
    <h2 class="mb-4">개인정보 수정</h2>

    <div v-if="profile" class="row">
      <!-- 개인정보 수정 섹션 -->
      <div class="col-md-6 mb-4">
        <div class="card">
          <div class="card-header bg-danger text-white">
            <h5 class="mb-0">개인정보 수정</h5>
          </div>
          <div class="card-body">
            <div class="mb-3">
              <label class="form-label fw-bold">아이디</label>
              <input type="text" class="form-control" :value="profile.username" disabled>
              <small class="text-muted">아이디는 변경할 수 없습니다.</small>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">닉네임</label>
              <input v-model="editForm.nickname" type="text" class="form-control">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">이메일</label>
              <input v-model="editForm.email" type="email" class="form-control">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">전화번호</label>
              <input v-model="editForm.phone" type="text" class="form-control">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">관심 운동 부위</label>
              <input v-model="editForm.interests" type="text" class="form-control" 
                     placeholder="예: 복근, 등, 하체 등">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">관심 운동</label>
              <input v-model="editForm.favoriteExercise" type="text" class="form-control" 
                     placeholder="예: 요가, 필라테스, 웨이트 등">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">거주지</label>
              <input v-model="editForm.location" type="text" class="form-control" 
                     placeholder="예: 서울, 부산 등">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">나이</label>
              <input v-model.number="editForm.age" type="number" class="form-control">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">성별</label>
              <select v-model="editForm.gender" class="form-select">
                <option value="">선택 안함</option>
                <option value="남성">남성</option>
                <option value="여성">여성</option>
                <option value="기타">기타</option>
              </select>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">신장 (cm)</label>
              <input v-model.number="editForm.height" type="number" class="form-control" 
                     placeholder="예: 170">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">체중 (kg)</label>
              <input v-model.number="editForm.weight" type="number" step="0.1" class="form-control" 
                     placeholder="예: 65.5">
            </div>
            <div v-if="editForm.height && editForm.weight" class="mb-3">
              <label class="form-label fw-bold">BMI</label>
              <div class="d-flex align-items-center">
                <input type="text" class="form-control" :value="calculateBMI()" disabled>
                <span class="ms-2 badge" :class="getBMIClass()">{{ getBMIStatus() }}</span>
              </div>
              <small class="text-muted">BMI = 체중(kg) ÷ (신장(m))²</small>
            </div>
            
            <hr>
            
            <div class="mb-3">
              <label class="form-label fw-bold text-danger">비밀번호 변경</label>
              <input v-model="editForm.password" type="password" class="form-control" 
                     placeholder="변경하지 않으려면 비워두세요">
              <small class="text-muted">비밀번호를 변경하려면 새 비밀번호를 입력하세요.</small>
            </div>
            
            <div class="d-grid gap-2">
              <button class="btn btn-success" @click="saveProfile">저장</button>
              <button class="btn btn-secondary" @click="$router.push('/profile')">취소</button>
            </div>
          </div>
        </div>
      </div>

      <!-- 활동 내역 섹션 -->
      <div class="col-md-6 mb-4">
        <div class="card mb-3">
          <div class="card-header bg-success text-white">
            <h5 class="mb-0">내가 업로드한 영상 ({{ userVideos.length }}개)</h5>
          </div>
          <div class="card-body" style="max-height: 300px; overflow-y: auto;">
            <div v-if="userVideos.length === 0" class="text-muted">
              업로드한 영상이 없습니다.
            </div>
            <div v-else>
              <div v-for="video in userVideos" :key="video.id" class="mb-2 p-2 border rounded cursor-pointer"
                   @click="goToVideo(video.id)" style="cursor: pointer;">
                <div class="d-flex align-items-center">
                  <img :src="video.thumbnailUrl || `https://img.youtube.com/vi/${video.youtubeId}/default.jpg`"
                       alt="썸네일" class="me-2" style="width: 80px; height: 60px; object-fit: cover;">
                  <div class="flex-grow-1">
                    <div class="fw-bold">{{ video.title }}</div>
                    <small class="text-muted">{{ video.bodyPart }}</small>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="card mb-3">
          <div class="card-header bg-info text-white">
            <h5 class="mb-0">내가 작성한 리뷰 ({{ userReviews.length }}개)</h5>
          </div>
          <div class="card-body" style="max-height: 300px; overflow-y: auto;">
            <div v-if="userReviews.length === 0" class="text-muted">
              작성한 리뷰가 없습니다.
            </div>
            <div v-else>
              <div v-for="review in userReviews" :key="review.id" class="mb-2 p-2 border rounded cursor-pointer"
                   @click="goToVideo(review.videoId)" style="cursor: pointer;">
                <div class="d-flex align-items-center">
                  <img :src="review.thumbnailUrl || `https://img.youtube.com/vi/${review.youtubeId}/default.jpg`"
                       alt="썸네일" class="me-2" style="width: 80px; height: 60px; object-fit: cover;">
                  <div class="flex-grow-1">
                    <div class="mb-1">
                      <span class="text-warning">★</span> {{ review.rating }}
                    </div>
                    <div class="text-truncate">{{ review.content }}</div>
                    <small class="text-muted">{{ review.videoTitle }}</small>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="card-header bg-warning text-dark">
            <h5 class="mb-0">내가 찜한 영상 ({{ wishlistVideos.length }}개)</h5>
          </div>
          <div class="card-body" style="max-height: 300px; overflow-y: auto;">
            <div v-if="wishlistVideos.length === 0" class="text-muted">
              찜한 영상이 없습니다.
            </div>
            <div v-else>
              <div v-for="video in wishlistVideos" :key="video.id" class="mb-2 p-2 border rounded cursor-pointer"
                   @click="goToVideo(video.id)" style="cursor: pointer;">
                <div class="d-flex align-items-center">
                  <img :src="video.thumbnailUrl || `https://img.youtube.com/vi/${video.youtubeId}/default.jpg`"
                       alt="썸네일" class="me-2" style="width: 80px; height: 60px; object-fit: cover;">
                  <div class="flex-grow-1">
                    <div class="fw-bold">{{ video.title }}</div>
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
.cursor-pointer:hover {
  background-color: #f8f9fa;
}
</style>
