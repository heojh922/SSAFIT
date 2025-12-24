<template>
  <div class="post-create-container">
    <h2 class="page-title">{{ isEditMode ? '글 수정' : '글쓰기' }}</h2>
    
    <div class="form-container">
      <div class="form-group">
        <label>카테고리</label>
        <select v-model="post.category" class="dark-input">
          <option v-for="cat in categories" :key="cat" :value="cat">{{ cat }}</option>
        </select>
      </div>
      
      <div class="form-group">
        <label>제목</label>
        <input v-model="post.title" type="text" class="dark-input" placeholder="제목을 입력하세요">
      </div>
      
      <div class="form-group">
        <label>내용</label>
        <textarea v-model="post.content" class="dark-input content-area" placeholder="내용을 입력하세요"></textarea>
      </div>
      
      <div class="actions">
        <button @click="submitPost" class="btn-submit">{{ isEditMode ? '수정' : '등록' }}</button>
        <button @click="$router.go(-1)" class="btn-cancel">취소</button>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../services/api'

export default {
  name: 'PostCreate',
  data() {
    return {
      post: {
        title: '',
        content: '',
        category: '헬스'
      },
      categories: ['헬스', '요가', '수영', '축구', '필라테스', '농구', '태권도'],
      isEditMode: false
    }
  },
  async created() {
    const id = this.$route.params.id
    if (id) {
      this.isEditMode = true
      await this.loadPost(id)
    }
  },
  methods: {
    async loadPost(id) {
      try {
        const response = await api.getPost(id)
        this.post = response.data
      } catch (error) {
        console.error('게시글 로드 실패:', error)
        alert('게시글 정보를 불러오는데 실패했습니다.')
        this.$router.push('/community')
      }
    },
    async submitPost() {
      if (!this.post.title || !this.post.content) {
        alert('제목과 내용을 모두 입력해주세요.')
        return
      }
      
      try {
        if (this.isEditMode) {
          await api.updatePost(this.post.id, this.post)
          alert('게시글이 수정되었습니다.')
          this.$router.push(`/community/${this.post.id}`)
        } else {
          await api.createPost(this.post)
          alert('게시글이 등록되었습니다.')
          this.$router.push('/community')
        }
      } catch (error) {
        console.error('게시글 저장 실패:', error)
        alert('게시글 저장에 실패했습니다.')
      }
    }
  }
}
</script>

<style scoped>
.post-create-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  color: #fff;
}

.page-title {
  font-size: 1.8rem;
  margin-bottom: 30px;
  border-bottom: 2px solid #333;
  padding-bottom: 10px;
}

.form-container {
  background-color: #1e1e1e;
  padding: 30px;
  border-radius: 8px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: bold;
  color: #ccc;
}

.dark-input {
  width: 100%;
  background-color: #2a2a2a;
  border: 1px solid #444;
  color: #fff;
  padding: 10px;
  border-radius: 4px;
}

.dark-input:focus {
  outline: none;
  border-color: #3ea6ff;
}

.content-area {
  min-height: 300px;
  resize: vertical;
}

.actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.btn-submit {
  background-color: #3ea6ff;
  color: #0f0f0f;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  font-weight: bold;
  cursor: pointer;
}

.btn-cancel {
  background-color: #444;
  color: #fff;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
}
</style>
