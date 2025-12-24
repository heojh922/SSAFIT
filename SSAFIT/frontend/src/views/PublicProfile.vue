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
              <p class="form-control-plaintext">{{ profile.nickname || '없음' }}</p>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">이메일</label>
              <p class="form-control-plaintext">{{ profile.email }}</p>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">관심 운동 부위</label>
              <p class="form-control-plaintext">{{ profile.interests || '없음' }}</p>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">관심 운동</label>
              <p class="form-control-plaintext">{{ profile.favoriteExercise || '없음' }}</p>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">거주지</label>
              <p class="form-control-plaintext">{{ profile.location || '없음' }}</p>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">나이</label>
              <p class="form-control-plaintext">{{ profile.age || '없음' }}</p>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">성별</label>
              <p class="form-control-plaintext">{{ profile.gender || '없음' }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 활동 내역 섹션 -->
      <div class="col-md-6 mb-4">
        <div class="card mb-3">
          <div class="card-header bg-success text-white">
            <h5 class="mb-0">업로드한 영상 ({{ userVideos.length }}개)</h5>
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
            <h5 class="mb-0">작성한 리뷰 ({{ userReviews.length }}개)</h5>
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

        <!-- 찜한 영상 목록 -->
        <div class="card">
          <div class="card-header bg-warning text-dark">
            <h5 class="mb-0">찜한 영상 ({{ wishlistVideos.length }}개)</h5>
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

    <div v-else class="text-center mt-5">
      <p class="text-muted">사용자 정보를 불러오는 중...</p>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'PublicProfile',
  data() {
    return {
      profile: null,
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
        const userId = this.$route.params.id
        const response = await axios.get(`/api/wishlist/user/${userId}`, { withCredentials: true })
        this.wishlistVideos = response.data
      } catch (error) {
        console.error('찜한 영상 목록 로드 실패:', error)
      }
    },
    async loadProfile() {
      try {
        const userId = this.$route.params.id
        const response = await axios.get(`/api/users/${userId}`, { withCredentials: true })
        this.profile = response.data
      } catch (error) {
        console.error('프로필 로드 실패:', error)
        alert('사용자 정보를 불러올 수 없습니다.')
        this.$router.push('/')
      }
    },
    async loadUserVideos() {
      try {
        const userId = this.$route.params.id
        const response = await axios.get('/api/videos', { withCredentials: true })
        this.userVideos = response.data.filter(v => v.userId === parseInt(userId))
      } catch (error) {
        console.error('영상 목록 로드 실패:', error)
      }
    },
    async loadUserReviews() {
      try {
        const userId = this.$route.params.id
        const reviewsResponse = await axios.get('/api/reviews', { withCredentials: true })
        const videosResponse = await axios.get('/api/videos', { withCredentials: true })
        
        const myReviews = reviewsResponse.data.filter(r => r.userId === parseInt(userId))
        this.userReviews = myReviews.map(review => {
          const video = videosResponse.data.find(v => v.id === review.videoId)
          return {
            ...review,
            videoTitle: video?.title || '제목 없음',
            youtubeId: video?.youtubeId,
            thumbnailUrl: video?.thumbnailUrl
          }
        })
      } catch (error) {
        console.error('리뷰 목록 로드 실패:', error)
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
