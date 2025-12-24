<template>
  <div class="video-detail-container" v-if="video">
    <!-- 메인 컨텐츠 영역 -->
    <div class="main-content">
      <!-- 비디오 플레이어 섹션 -->
      <div class="video-player-section">
        <div class="video-wrapper">
          <iframe 
            :src="`https://www.youtube.com/embed/${video.youtubeId}?autoplay=1`" 
            title="YouTube video" 
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" 
            allowfullscreen>
          </iframe>
        </div>
      </div>

      <!-- 비디오 정보 및 액션 버튼 -->
      <div class="video-header">
        <h1 class="video-title">{{ video.title }}</h1>
        
        <div class="video-meta-bar">
          <div class="channel-info" @click="goToUserProfile(video.userId)" style="cursor: pointer;">
            <div class="channel-avatar">
              {{ video.channelName.charAt(0).toUpperCase() }}
            </div>
            <div class="channel-text">
              <span class="channel-name">{{ video.channelName }}</span>
              <span class="video-stats">조회수 {{ video.viewCount }}회 • {{ formatReviewDate(video.createdAt) }}</span>
            </div>
          </div>

          <div class="action-buttons">
            <button class="action-btn" @click="handleLike" :class="{ active: isLiked }">
              <span class="icon">👍</span>
              <span class="count">{{ video.likeCount }}</span>
            </button>
            <button class="action-btn" @click="handleDislike" :class="{ active: isDisliked }">
              <span class="icon">👎</span>
              <span class="count">{{ video.dislikeCount || 0 }}</span>
            </button>
            <button class="action-btn" @click="toggleWishlist" :class="{ active: isWishlisted }">
              <span class="icon">{{ isWishlisted ? '❤️' : '🤍' }}</span>
              <span class="text">찜하기</span>
            </button>
            <div v-if="isOwner" class="owner-actions">
              <button @click="showEditForm = true" class="btn-edit">✏️ 수정</button>
              <button @click="deleteVideo" class="btn-delete">🗑️ 삭제</button>
            </div>
          </div>
        </div>

        <div class="video-description-box">
          <div class="tags mb-2">
            <span class="tag">#{{ video.part }}</span>
            <span class="tag" v-if="video.exercise">#{{ video.exercise }}</span>
            <span class="tag">#{{ formatDuration(video.duration) }}</span>
          </div>
          <p class="description-text">{{ video.description }}</p>
        </div>
      </div>

      <!-- 수정 폼 (모달 형태) -->
      <div v-if="showEditForm" class="edit-modal-overlay">
        <div class="edit-modal">
          <h3>영상 정보 수정</h3>
          <div class="form-group">
            <label>제목</label>
            <input v-model="editForm.title" type="text" class="dark-input">
          </div>
          <div class="form-group">
            <label>설명</label>
            <textarea v-model="editForm.description" class="dark-input" rows="3"></textarea>
          </div>
          <div class="row">
            <div class="col-6">
              <label>운동 부위</label>
              <select v-model="editForm.part" class="dark-input">
                <option value="전신">전신</option>
                <option value="상체">상체</option>
                <option value="하체">하체</option>
                <option value="복부">복부</option>
                <option value="가슴">가슴</option>
                <option value="등">등</option>
                <option value="팔">팔</option>
                <option value="어깨">어깨</option>
              </select>
            </div>
            <div class="col-6">
              <label>채널명</label>
              <input v-model="editForm.channelName" type="text" class="dark-input">
            </div>
          </div>
          <div class="modal-actions">
            <button @click="updateVideo" class="btn-save">저장</button>
            <button @click="cancelEdit" class="btn-cancel">취소</button>
          </div>
        </div>
      </div>

      <!-- 리뷰 섹션 -->
      <div class="reviews-section">
        <h3 class="section-title">댓글 <span class="count">{{ reviews.length }}</span></h3>
        
        <!-- 리뷰 작성 -->
        <div class="review-input-area">
          <div class="user-avatar" v-if="currentUser">
            {{ currentUser.nickname ? currentUser.nickname.charAt(0) : 'U' }}
          </div>
          <div class="input-wrapper">
            <div class="rating-select">
              <span v-for="star in 5" :key="star" 
                    @click="newReview.rating = star"
                    class="star"
                    :class="{ active: star <= newReview.rating }">
                ★
              </span>
            </div>
            <textarea 
              v-model="newReview.content" 
              placeholder="댓글 추가..." 
              rows="1"
              @focus="showCommentActions = true"></textarea>
            <div class="comment-actions" v-if="showCommentActions || newReview.content">
              <button @click="showCommentActions = false" class="btn-cancel-comment">취소</button>
              <button @click="submitReview" class="btn-submit-comment" :disabled="!newReview.content">댓글</button>
            </div>
          </div>
        </div>

        <!-- 리뷰 목록 -->
        <div class="review-list">
          <div v-for="review in reviews" :key="review.id" class="review-card-container">
            <!-- Parent Review -->
            <div class="review-card">
              <div class="review-avatar">
                {{ (review.nickname || review.username || 'U').charAt(0) }}
              </div>
              <div class="review-content">
                <div class="review-header">
                  <span class="author" @click="goToUserProfile(review.userId)">
                    {{ review.nickname || review.username }}
                  </span>
                  <span class="time">{{ formatReviewDate(review.createdAt) }}</span>
                </div>
                <div class="review-rating">
                  <span class="stars">{{ '★'.repeat(review.rating) }}</span>
                </div>
                
                <!-- Edit Mode -->
                <div v-if="editingReview && editingReview.id === review.id" class="edit-mode">
                    <textarea v-model="editContent" class="edit-textarea dark-input"></textarea>
                    <div class="edit-actions">
                        <button @click="updateReviewContent" class="btn-save-edit">저장</button>
                        <button @click="cancelEditReview" class="btn-cancel-edit">취소</button>
                    </div>
                </div>
                <!-- View Mode -->
                <p v-else class="text">{{ review.content }}</p>

                <div class="review-actions">
                  <button @click="startReply(review)" class="btn-reply">답글</button>
                  <template v-if="currentUser && (currentUser.id === review.userId || currentUser.role === 'ADMIN')">
                    <button @click="startEditReview(review)" class="btn-edit-review">수정</button>
                    <button @click="deleteReview(review.id)" class="btn-delete-review">삭제</button>
                  </template>
                </div>
              </div>
            </div>

            <!-- Reply Input -->
            <div v-if="replyingTo && (replyingTo.id === review.id || (review.children && review.children.some(c => c.id === replyingTo.id)))" class="reply-input-area">
                <div class="reply-header">
                    <span class="reply-target">@{{ replyingTo.nickname || replyingTo.username }}</span> 님에게 답글 작성
                </div>
                <textarea v-model="replyContent" class="dark-input" placeholder="답글을 입력하세요..."></textarea>
                <div class="reply-actions">
                    <button @click="submitReply" class="btn-submit-reply">등록</button>
                    <button @click="cancelReply" class="btn-cancel-reply">취소</button>
                </div>
            </div>

            <!-- Children Reviews -->
            <div v-if="review.children && review.children.length > 0" class="children-reviews">
                <div v-for="child in review.children" :key="child.id" class="review-card child-review">
                    <div class="review-avatar small">
                        {{ (child.nickname || child.username || 'U').charAt(0) }}
                    </div>
                    <div class="review-content">
                        <div class="review-header">
                            <span class="author" @click="goToUserProfile(child.userId)">
                                {{ child.nickname || child.username }}
                            </span>
                            <span class="time">{{ formatReviewDate(child.createdAt) }}</span>
                        </div>
                        
                        <!-- Edit Mode for Child -->
                        <div v-if="editingReview && editingReview.id === child.id" class="edit-mode">
                            <textarea v-model="editContent" class="edit-textarea dark-input"></textarea>
                            <div class="edit-actions">
                                <button @click="updateReviewContent" class="btn-save-edit">저장</button>
                                <button @click="cancelEditReview" class="btn-cancel-edit">취소</button>
                            </div>
                        </div>
                        <!-- View Mode for Child -->
                        <p v-else class="text">
                            <span v-if="getMention(child.content)" class="mention">{{ getMention(child.content) }}</span>
                            {{ getContentBody(child.content) }}
                        </p>

                        <div class="review-actions" v-if="currentUser">
                            <button @click="startReply(child)" class="btn-reply">답글</button>
                            <template v-if="currentUser.id === child.userId || currentUser.role === 'ADMIN'">
                                <button @click="startEditReview(child)" class="btn-edit-review">수정</button>
                                <button @click="deleteReview(child.id)" class="btn-delete-review">삭제</button>
                            </template>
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
import api from '../services/api'
import axios from 'axios'

export default {
  name: 'VideoDetail',
  data() {
    return {
      video: null,
      reviews: [],
      currentUser: null,
      showEditForm: false,
      showCommentActions: false,
      isLiked: false,
      isDisliked: false,
      isWishlisted: false,
      editForm: {
        title: '',
        description: '',
        part: '',
        channelName: '',
        thumbnailUrl: ''
      },
      newReview: {
        videoId: null,
        userId: null,
        rating: 5,
        content: ''
      },
      replyingTo: null,
      replyContent: '',
      editingReview: null,
      editContent: ''
    }
  },
  computed: {
    isOwner() {
      return this.currentUser && this.video && this.currentUser.id === this.video.userId
    }
  },
  async mounted() {
    await this.checkLoginStatus()
    await this.loadVideo()
    this.loadReviews()
    this.checkLocalInteractionState()
  },
  methods: {
    goToUserProfile(userId) {
      if (userId) {
        this.$router.push(`/profile/${userId}`)
      }
    },
    async checkLocalInteractionState() {
      if (!this.video) return
      
      // 찜하기 상태 확인 (서버)
      if (this.currentUser) {
        try {
          const response = await api.get(`/wishlist/check/${this.video.id}`)
          this.isWishlisted = response.data.isWishlisted
        } catch (error) {
          console.error('찜 상태 확인 실패:', error)
        }
      } else {
        this.isWishlisted = false
      }
      
      // 좋아요/싫어요 상태는 로컬스토리지에 임시 저장 (실제로는 DB UserInteraction 테이블 필요)
      const likedVideos = JSON.parse(localStorage.getItem('likedVideos') || '[]')
      const dislikedVideos = JSON.parse(localStorage.getItem('dislikedVideos') || '[]')
      
      this.isLiked = likedVideos.includes(this.video.id)
      this.isDisliked = dislikedVideos.includes(this.video.id)
    },
    async handleLike() {
      if (!this.currentUser) {
        alert('로그인이 필요한 서비스입니다.')
        return
      }

      try {
        if (this.isLiked) {
          // 이미 좋아요 상태면 취소
          await api.post(`/videos/${this.video.id}/unlike`)
          this.video.likeCount--
          this.isLiked = false
          
          let liked = JSON.parse(localStorage.getItem('likedVideos') || '[]')
          liked = liked.filter(id => id !== this.video.id)
          localStorage.setItem('likedVideos', JSON.stringify(liked))
        } else {
          // 싫어요 상태였다면 싫어요 취소 먼저
          if (this.isDisliked) {
            await api.post(`/videos/${this.video.id}/undislike`)
            this.video.dislikeCount--
            this.isDisliked = false
            
            let disliked = JSON.parse(localStorage.getItem('dislikedVideos') || '[]')
            disliked = disliked.filter(id => id !== this.video.id)
            localStorage.setItem('dislikedVideos', JSON.stringify(disliked))
          }
          
          // 좋아요 실행
          await api.post(`/videos/${this.video.id}/like`)
          this.video.likeCount++
          this.isLiked = true
          
          const liked = JSON.parse(localStorage.getItem('likedVideos') || '[]')
          liked.push(this.video.id)
          localStorage.setItem('likedVideos', JSON.stringify(liked))
        }
      } catch (error) {
        console.error('좋아요 처리 실패:', error)
        if (error.response && error.response.status === 401) {
          alert('로그인이 필요한 서비스입니다.')
        }
      }
    },
    async handleDislike() {
      if (!this.currentUser) {
        alert('로그인이 필요한 서비스입니다.')
        return
      }

      try {
        if (this.isDisliked) {
          // 이미 싫어요 상태면 취소
          await api.post(`/videos/${this.video.id}/undislike`)
          this.video.dislikeCount--
          this.isDisliked = false
          
          let disliked = JSON.parse(localStorage.getItem('dislikedVideos') || '[]')
          disliked = disliked.filter(id => id !== this.video.id)
          localStorage.setItem('dislikedVideos', JSON.stringify(disliked))
        } else {
          // 좋아요 상태였다면 좋아요 취소 먼저
          if (this.isLiked) {
            await api.post(`/videos/${this.video.id}/unlike`)
            this.video.likeCount--
            this.isLiked = false
            
            let liked = JSON.parse(localStorage.getItem('likedVideos') || '[]')
            liked = liked.filter(id => id !== this.video.id)
            localStorage.setItem('likedVideos', JSON.stringify(liked))
          }
          
          // 싫어요 실행
          await api.post(`/videos/${this.video.id}/dislike`)
          this.video.dislikeCount = (this.video.dislikeCount || 0) + 1
          this.isDisliked = true
          
          const disliked = JSON.parse(localStorage.getItem('dislikedVideos') || '[]')
          disliked.push(this.video.id)
          localStorage.setItem('dislikedVideos', JSON.stringify(disliked))
        }
      } catch (error) {
        console.error('싫어요 처리 실패:', error)
        if (error.response && error.response.status === 401) {
          alert('로그인이 필요한 서비스입니다.')
        }
      }
    },
    async toggleWishlist() {
      if (!this.currentUser) {
        alert('로그인이 필요한 서비스입니다.')
        return
      }

      try {
        if (this.isWishlisted) {
          await api.delete(`/wishlist/${this.video.id}`)
          this.isWishlisted = false
          alert('찜한 목록에서 제거되었습니다.')
        } else {
          await api.post(`/wishlist/${this.video.id}`)
          this.isWishlisted = true
          alert('찜한 목록에 추가되었습니다.')
        }
      } catch (error) {
        console.error('찜하기 처리 실패:', error)
        alert('찜하기 처리에 실패했습니다.')
      }
    },
    async checkLoginStatus() {
      try {
        const response = await api.get('/users/session')
        if (response.data.success) {
          this.currentUser = response.data.user
          this.newReview.userId = this.currentUser.id
        }
      } catch (error) {
        this.currentUser = null
      }
    },
    async loadVideo() {
      try {
        const response = await api.getVideo(this.$route.params.id)
        this.video = response.data
        this.newReview.videoId = this.video.id
        // 수정 폼 초기화
        this.editForm = {
          title: this.video.title,
          description: this.video.description,
          part: this.video.part,
          channelName: this.video.channelName,
          thumbnailUrl: this.video.thumbnailUrl
        }
      } catch (error) {
        console.error('영상 로드 실패:', error)
        alert('영상을 불러오는데 실패했습니다.')
      }
    },
    async updateVideo() {
      if (!this.editForm.title) {
        alert('제목은 필수입니다.')
        return
      }

      try {
        await api.put(`/videos/${this.video.id}`, this.editForm)
        alert('영상 정보가 수정되었습니다.')
        this.showEditForm = false
        await this.loadVideo()
      } catch (error) {
        console.error('영상 수정 실패:', error)
        alert('영상 수정에 실패했습니다: ' + (error.response?.data?.message || error.message))
      }
    },
    cancelEdit() {
      this.showEditForm = false
      this.editForm = {
        title: this.video.title,
        description: this.video.description,
        part: this.video.part,
        channelName: this.video.channelName,
        thumbnailUrl: this.video.thumbnailUrl
      }
    },
    async deleteVideo() {
      if (!confirm('정말로 이 영상을 삭제하시겠습니까?')) {
        return
      }

      try {
        await api.delete(`/videos/${this.video.id}`)
        alert('영상이 삭제되었습니다.')
        this.$router.push('/videos')
      } catch (error) {
        console.error('영상 삭제 실패:', error)
        alert('영상 삭제에 실패했습니다: ' + (error.response?.data?.message || error.message))
      }
    },
    async loadReviews() {
      try {
        const response = await api.getReviewsByVideoId(this.$route.params.id)
        this.reviews = response.data
      } catch (error) {
        console.error('리뷰 로드 실패:', error)
      }
    },
    async submitReview() {
      if (!this.currentUser) {
        alert('로그인이 필요합니다.')
        return
      }
      if (!this.newReview.content || !this.newReview.content.trim()) {
        alert('댓글 내용을 입력해주세요.')
        return
      }
      
      try {
        await api.createReview(this.newReview)
        this.newReview.content = ''
        this.newReview.rating = 5
        this.showCommentActions = false
        this.loadReviews()
      } catch (error) {
        console.error('댓글 등록 실패:', error)
        alert('댓글 등록에 실패했습니다.')
      }
    },
    async deleteReview(reviewId) {
      if (confirm('리뷰를 삭제하시겠습니까?')) {
        try {
          await api.deleteReview(reviewId)
          this.loadReviews()
        } catch (error) {
          console.error('리뷰 삭제 실패:', error)
          alert('리뷰 삭제에 실패했습니다.')
        }
      }
    },
    startReply(review) {
      this.replyingTo = review
      this.replyContent = ''
    },
    cancelReply() {
      this.replyingTo = null
      this.replyContent = ''
    },
    async submitReply() {
      if (!this.currentUser) {
        alert('로그인이 필요합니다.')
        return
      }
      if (!this.replyContent || !this.replyContent.trim()) {
        alert('답글 내용을 입력해주세요.')
        return
      }

      // 대댓글의 대댓글인 경우 (replyingTo가 이미 child인 경우)
      // 부모 ID는 유지하되, 내용은 @닉네임 + 내용 형식으로 저장
      const isNestedReply = !!this.replyingTo.parentId
      const parentId = isNestedReply ? this.replyingTo.parentId : this.replyingTo.id
      
      let content = this.replyContent
      if (isNestedReply) {
        content = `@${this.replyingTo.nickname} ${content}`
      }

      const reply = {
        videoId: this.video.id,
        userId: this.currentUser.id,
        rating: 5, // 답글은 평점 기본값
        content: content,
        parentId: parentId
      }

      try {
        await api.createReview(reply)
        this.cancelReply()
        this.loadReviews()
      } catch (error) {
        console.error('답글 등록 실패:', error)
        alert('답글 등록에 실패했습니다.')
      }
    },
    startEditReview(review) {
      this.editingReview = review
      this.editContent = review.content
    },
    cancelEditReview() {
      this.editingReview = null
      this.editContent = ''
    },
    async updateReviewContent() {
      if (!this.editContent || !this.editContent.trim()) {
        alert('댓글 내용을 입력해주세요.')
        return
      }

      const updatedReview = {
        ...this.editingReview,
        content: this.editContent
      }

      try {
        await api.updateReview(this.editingReview.id, updatedReview)
        this.cancelEditReview()
        this.loadReviews()
      } catch (error) {
        console.error('댓글 수정 실패:', error)
        alert('댓글 수정에 실패했습니다.')
      }
    },
    formatDuration(seconds) {
      if (!seconds) return '0:00'
      const minutes = Math.floor(seconds / 60)
      const secs = seconds % 60
      return `${minutes}:${secs.toString().padStart(2, '0')}`
    },
    formatReviewDate(dateString) {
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
        return date.toLocaleDateString('ko-KR')
      }
    },
    goToUserProfile(userId) {
      this.$router.push(`/profile/${userId}`)
    },
    getMention(content) {
      if (!content || !content.startsWith('@')) return null
      const spaceIndex = content.indexOf(' ')
      if (spaceIndex === -1) return content // 전체가 멘션인 경우
      return content.substring(0, spaceIndex)
    },
    getContentBody(content) {
      if (!content) return ''
      if (content.startsWith('@')) {
        const spaceIndex = content.indexOf(' ')
        if (spaceIndex !== -1) {
          return content.substring(spaceIndex + 1)
        }
        return '' // 전체가 멘션인 경우 내용은 없음
      }
      return content
    }
  }
}
</script>

<style scoped>
.video-detail-container {
  background-color: #0f0f0f;
  color: #fff;
  min-height: 100vh;
  padding-bottom: 50px;
}

.main-content {
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px;
}

/* Video Player */
.video-player-section {
  margin-bottom: 20px;
}

.video-wrapper {
  position: relative;
  padding-bottom: 56.25%; /* 16:9 Aspect Ratio */
  height: 0;
  overflow: hidden;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.5);
}

.video-wrapper iframe {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

/* Video Header */
.video-title {
  font-size: 1.5rem;
  font-weight: 700;
  margin-bottom: 12px;
  line-height: 1.4;
}

.video-meta-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}

.channel-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.channel-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(45deg, #ff3cac, #784ba0);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 1.2rem;
}

.channel-text {
  display: flex;
  flex-direction: column;
}

.channel-name {
  font-weight: 600;
  font-size: 1rem;
}

.video-stats {
  font-size: 0.85rem;
  color: #aaa;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  background-color: rgba(255,255,255,0.1);
  border: none;
  border-radius: 18px;
  padding: 8px 16px;
  color: #fff;
  font-size: 0.9rem;
  cursor: pointer;
  transition: background-color 0.2s;
}

.action-btn:hover {
  background-color: rgba(255,255,255,0.2);
}

.action-btn.active {
  background-color: #fff;
  color: #0f0f0f;
}

.owner-actions {
  display: flex;
  gap: 8px;
  margin-left: 12px;
  padding-left: 12px;
  border-left: 1px solid rgba(255,255,255,0.2);
}

.btn-edit, .btn-delete {
  background: none;
  border: none;
  color: #aaa;
  cursor: pointer;
  font-size: 0.9rem;
}

.btn-edit:hover { color: #fff; }
.btn-delete:hover { color: #ff4d4d; }

/* Description Box */
.video-description-box {
  background-color: rgba(255,255,255,0.05);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 24px;
}

.tags {
  display: flex;
  gap: 8px;
}

.tag {
  font-size: 0.85rem;
  color: #3ea6ff;
}

.description-text {
  font-size: 0.95rem;
  line-height: 1.5;
  white-space: pre-wrap;
  color: #eee;
}

/* Reviews Section */
.reviews-section {
  margin-top: 32px;
}

.section-title {
  font-size: 1.2rem;
  margin-bottom: 24px;
}

.count {
  color: #aaa;
  font-size: 1rem;
  margin-left: 8px;
}

.review-input-area {
  display: flex;
  gap: 16px;
  margin-bottom: 32px;
}

.user-avatar, .review-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #555;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  flex-shrink: 0;
}

.input-wrapper {
  flex-grow: 1;
}

.input-wrapper textarea {
  width: 100%;
  background: transparent;
  border: none;
  border-bottom: 1px solid rgba(255,255,255,0.2);
  color: #fff;
  padding: 8px 0;
  resize: none;
  transition: border-color 0.2s;
}

.input-wrapper textarea:focus {
  outline: none;
  border-bottom-color: #fff;
  min-height: 60px;
}

.rating-select {
  margin-bottom: 8px;
}

.star {
  cursor: pointer;
  color: #555;
  font-size: 1.2rem;
  margin-right: 2px;
}

.star.active {
  color: #ffc107;
}

.comment-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 8px;
}

.btn-cancel-comment {
  background: none;
  border: none;
  color: #fff;
  padding: 8px 16px;
  border-radius: 18px;
  cursor: pointer;
}

.btn-submit-comment {
  background-color: #3ea6ff;
  color: #0f0f0f;
  border: none;
  padding: 8px 16px;
  border-radius: 18px;
  font-weight: 600;
  cursor: pointer;
}

.btn-submit-comment:disabled {
  background-color: #333;
  color: #777;
  cursor: not-allowed;
}

/* Review List */
.review-card {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.review-content {
  flex-grow: 1;
}

.review-header {
  margin-bottom: 4px;
}

.author {
  font-weight: 600;
  font-size: 0.9rem;
  margin-right: 8px;
  cursor: pointer;
}

.time {
  font-size: 0.8rem;
  color: #aaa;
}

.review-rating .stars {
  color: #ffc107;
  font-size: 0.8rem;
}

.review-content .text {
  margin-top: 6px;
  font-size: 0.95rem;
  line-height: 1.4;
}

.review-actions {
  margin-top: 8px;
}

.btn-delete-review {
  background: none;
  border: none;
  color: #aaa;
  font-size: 0.8rem;
  cursor: pointer;
  padding: 0;
}

.btn-delete-review:hover {
  color: #ff4d4d;
}

/* Edit Modal */
.edit-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0,0,0,0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.edit-modal {
  background-color: #1f1f1f;
  padding: 24px;
  border-radius: 12px;
  width: 100%;
  max-width: 500px;
}

.dark-input {
  width: 100%;
  background-color: #121212;
  border: 1px solid #333;
  color: #fff;
  padding: 8px 12px;
  border-radius: 4px;
  margin-bottom: 16px;
}

.dark-input:focus {
  outline: none;
  border-color: #3ea6ff;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 16px;
}

.btn-save {
  background-color: #3ea6ff;
  color: #0f0f0f;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  font-weight: 600;
  cursor: pointer;
}

.btn-cancel {
  background: none;
  border: none;
  color: #fff;
  padding: 8px 16px;
  cursor: pointer;
}

/* Nested Comments & Edit Styles */
.children-reviews {
  margin-left: 50px;
  margin-top: 10px;
  border-left: 2px solid #333;
  padding-left: 10px;
}

.child-review {
  margin-bottom: 10px;
}

.review-avatar.small {
  width: 30px;
  height: 30px;
  font-size: 0.9rem;
}

.mention {
  color: #3ea6ff;
  font-weight: bold;
  margin-right: 5px;
}

.reply-input-area {
  margin-left: 50px;
  margin-top: 10px;
  margin-bottom: 20px;
  background-color: #1e1e1e;
  padding: 15px;
  border-radius: 8px;
}

.reply-header {
  margin-bottom: 10px;
  font-size: 0.9rem;
  color: #aaa;
}

.reply-target {
  color: #3ea6ff;
  font-weight: bold;
}

.reply-actions, .edit-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 10px;
}

.btn-submit-reply, .btn-save-edit {
  background-color: #3ea6ff;
  color: #0f0f0f;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  font-weight: 600;
  cursor: pointer;
  font-size: 0.9rem;
}

.btn-cancel-reply, .btn-cancel-edit {
  background: none;
  border: 1px solid #555;
  color: #fff;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
}

.btn-reply, .btn-edit-review {
  background: none;
  border: none;
  color: #aaa;
  cursor: pointer;
  font-size: 0.8rem;
  padding: 4px 8px;
}

.btn-reply:hover, .btn-edit-review:hover {
  color: #fff;
}

.edit-mode {
  margin-top: 10px;
}

.edit-textarea {
  width: 100%;
  min-height: 80px;
  resize: vertical;
}
</style>
