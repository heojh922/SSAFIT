<template>
  <div class="container mt-4 community-container">
    <!-- 영상/커뮤니티 탭 -->
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div class="btn-group" role="group">
        <button type="button" class="btn btn-primary" style="opacity: 0.5;" @click="goToVideoList">영상</button>
        <button type="button" class="btn btn-primary">커뮤니티</button>
      </div>
      <!-- 레이아웃 정렬을 위한 더미 요소 (VideoList와 동일한 너비 확보) -->
      <button class="btn btn-success" style="visibility: hidden; pointer-events: none;">
        ➕ 영상 추가
      </button>
    </div>

    <div class="community-header">
      <h2 class="page-title">커뮤니티</h2>
      <div class="category-list">
        <button 
          v-for="cat in categories" 
          :key="cat"
          :class="['category-btn', { active: currentCategory === cat }]"
          @click="selectCategory(cat)">
          {{ cat }}
        </button>
      </div>
    </div>

    <div class="board-container">
      <div class="board-header">
        <span class="total-count">전체 {{ filteredPosts.length }}개</span>
        <button @click="goToWrite" class="btn-write">글쓰기</button>
      </div>

      <div class="post-list">
        <div class="post-header-row">
          <div class="col-id">번호</div>
          <div class="col-category">분류</div>
          <div class="col-title">제목</div>
          <div class="col-author">글쓴이</div>
          <div class="col-date">날짜</div>
          <div class="col-views">조회</div>
        </div>
        
        <div v-if="isLoading" class="loading-message">
          로딩 중...
        </div>
        <div v-else-if="filteredPosts.length === 0" class="empty-message">
          게시글이 없습니다.
        </div>
        <div v-else v-for="post in filteredPosts" :key="post.id" class="post-item" @click="goToDetail(post.id)">
          <div class="col-id">{{ post.id }}</div>
          <div class="col-category"><span class="category-tag">{{ post.category }}</span></div>
          <div class="col-title">
            {{ post.title }}
            <span v-if="post.commentCount > 0" class="comment-count">[{{ post.commentCount }}]</span>
          </div>
          <div class="col-author">{{ post.userNickname }}</div>
          <div class="col-date">{{ formatDate(post.createdAt) }}</div>
          <div class="col-views">{{ post.viewCount }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../services/api'
import { EXERCISES } from '../constants/exercises'

export default {
  name: 'Community',
  data() {
    return {
      posts: [],
      currentCategory: '전체',
      categories: ['전체', ...EXERCISES],
      isLoading: false
    }
  },
  computed: {
    filteredPosts() {
      if (this.currentCategory === '전체') {
        return this.posts
      }
      return this.posts.filter(post => post.category === this.currentCategory)
    }
  },
  mounted() {
    this.loadPosts()
  },
  methods: {
    async loadPosts() {
      this.isLoading = true
      try {
        const response = await api.getPosts()
        // ID 오름차순 정렬 (날짜 오름차순과 동일)
        this.posts = response.data.sort((a, b) => a.id - b.id)
      } catch (error) {
        console.error('게시글 로드 실패:', error)
      } finally {
        this.isLoading = false
      }
    },
    goToVideoList() {
      this.$router.push('/videos')
    },
    selectCategory(category) {
      this.currentCategory = category
    },
    goToDetail(id) {
      this.$router.push(`/community/${id}`)
    },
    goToWrite() {
      this.$router.push('/community/write')
    },
    formatDate(dateString) {
      const date = new Date(dateString)
      const now = new Date()
      const isToday = date.toDateString() === now.toDateString()
      
      if (isToday) {
        return date.toLocaleTimeString('ko-KR', { hour: '2-digit', minute: '2-digit', hour12: false })
      } else {
        return date.toLocaleDateString('ko-KR', { month: '2-digit', day: '2-digit' })
      }
    }
  }
}
</script>

<style scoped>
.community-container {
  color: #fff;
}

.page-title {
  font-size: 2rem;
  font-weight: bold;
  margin-bottom: 20px;
  border-bottom: 2px solid #333;
  padding-bottom: 10px;
}

.category-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 30px;
  padding: 15px;
  background-color: #1e1e1e;
  border-radius: 8px;
}

.category-btn {
  background: none;
  border: 1px solid #444;
  color: #aaa;
  padding: 8px 16px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s;
}

.category-btn:hover {
  border-color: #fff;
  color: #fff;
}

.category-btn.active {
  background-color: #3ea6ff;
  border-color: #3ea6ff;
  color: #0f0f0f;
  font-weight: bold;
}

.board-container {
  background-color: #1e1e1e;
  border-radius: 8px;
  padding: 20px;
  min-height: 500px;
}

.board-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.total-count {
  color: #aaa;
  font-size: 0.9rem;
}

.btn-write {
  background-color: #3ea6ff;
  color: #0f0f0f;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  font-weight: bold;
  cursor: pointer;
}

/* List Style (DogDrip inspired) */
.post-list {
  border-top: 1px solid #444;
}

.post-header-row {
  display: flex;
  padding: 12px 10px;
  background-color: #2a2a2a;
  font-weight: bold;
  color: #ccc;
  font-size: 0.9rem;
  text-align: center;
}

.post-item {
  display: flex;
  padding: 12px 10px;
  border-bottom: 1px solid #333;
  cursor: pointer;
  transition: background-color 0.1s;
  align-items: center;
}

.post-item:hover {
  background-color: #2a2a2a;
}

.col-id { width: 60px; text-align: center; color: #777; }
.col-category { width: 80px; text-align: center; }
.col-title { flex-grow: 1; padding-left: 10px; text-align: left; }
.col-author { width: 120px; text-align: center; color: #aaa; }
.col-date { width: 80px; text-align: center; color: #777; font-size: 0.85rem; }
.col-views { width: 60px; text-align: center; color: #777; font-size: 0.85rem; }

.category-tag {
  background-color: #333;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 0.8rem;
  color: #ddd;
}

.comment-count {
  color: #3ea6ff;
  font-size: 0.85rem;
  margin-left: 4px;
  font-weight: bold;
}

.loading-message, .empty-message {
  padding: 50px;
  text-align: center;
  color: #777;
}
</style>
