<template>
  <div class="container mt-4">
    <h2 class="mb-4">회원정보</h2>

    <div v-if="profile" class="row">
      <!-- 공개 정보 섹션 -->
      <div class="col-md-6 mb-4">
        <div class="card">
          <div class="card-header bg-primary text-white">
            <h5 class="mb-0">기본 정보</h5>
          </div>
          <div class="card-body">
            <div class="mb-3">
              <label class="form-label fw-bold">아이디</label>
              <p class="form-control-plaintext">{{ profile.username }}</p>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">닉네임</label>
              <input v-model="editForm.nickname" type="text" class="form-control" :disabled="!isEditing">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">이메일</label>
              <input v-model="editForm.email" type="email" class="form-control" :disabled="!isEditing">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">전화번호</label>
              <input v-model="editForm.phone" type="text" class="form-control" :disabled="!isEditing">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">관심 운동 부위</label>
              <input v-model="editForm.interests" type="text" class="form-control" :disabled="!isEditing" 
                     placeholder="예: 복근, 등, 하체 등">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">관심 운동</label>
              <input v-model="editForm.favoriteExercise" type="text" class="form-control" :disabled="!isEditing" 
                     placeholder="예: 요가, 필라테스, 웨이트 등">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">거주지</label>
              <input v-model="editForm.location" type="text" class="form-control" :disabled="!isEditing" 
                     placeholder="예: 서울, 부산 등">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">나이</label>
              <input v-model.number="editForm.age" type="number" class="form-control" :disabled="!isEditing">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">성별</label>
              <select v-model="editForm.gender" class="form-select" :disabled="!isEditing">
                <option value="">선택 안함</option>
                <option value="남성">남성</option>
                <option value="여성">여성</option>
                <option value="기타">기타</option>
              </select>
            </div>
            
            <div v-if="!isEditing" class="d-grid gap-2">
              <button class="btn btn-primary" @click="startEdit">정보 수정</button>
            </div>
            <div v-else class="d-grid gap-2">
              <button class="btn btn-success" @click="saveProfile">저장</button>
              <button class="btn btn-secondary" @click="cancelEdit">취소</button>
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
      // UserProfile은 다른 사람의 프로필일 수도 있으므로, 
      // 현재 로그인한 사용자의 프로필인 경우에만 로컬스토리지의 찜 목록을 보여줌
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
.cursor-pointer:hover {
  background-color: #f8f9fa;
}
</style>
