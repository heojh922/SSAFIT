<template>
  <div class="post-detail-container" v-if="post">
    <div class="post-header">
      <div class="category-badge">{{ post.category }}</div>
      <h1 class="post-title">{{ post.title }}</h1>
      <div class="post-meta">
        <span class="author">{{ post.userNickname }}</span>
        <span class="separator">|</span>
        <span class="date">{{ formatDate(post.createdAt) }}</span>
        <span class="separator">|</span>
        <span class="views">조회 {{ post.viewCount }}</span>
      </div>
      <div class="post-actions" v-if="isOwner">
        <button @click="editPost" class="btn-edit">수정</button>
        <button @click="deletePost" class="btn-delete">삭제</button>
      </div>
    </div>

    <div class="post-content">
      {{ post.content }}
    </div>

    <!-- 댓글 섹션 -->
    <div class="comments-section">
      <h3 class="section-title">댓글 <span class="count">{{ comments.length }}</span></h3>
      
      <!-- 댓글 작성 -->
      <div class="comment-input-area">
        <textarea 
          v-model="newComment" 
          placeholder="댓글을 남겨보세요" 
          class="dark-input"
          rows="3"></textarea>
        <div class="input-actions">
          <button @click="submitComment" class="btn-submit-comment">등록</button>
        </div>
      </div>

      <!-- 댓글 목록 -->
      <div class="comment-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item-container">
          <!-- Parent Comment -->
          <div class="comment-item">
            <div class="comment-header">
              <span class="comment-author">{{ comment.userNickname }}</span>
              <span class="comment-date">{{ formatDate(comment.createdAt) }}</span>
            </div>
            
            <!-- Edit Mode -->
            <div v-if="editingCommentId === comment.id" class="edit-input-area">
              <textarea v-model="editContent" class="dark-input" rows="2"></textarea>
              <div class="edit-actions">
                <button @click="updateComment(comment)" class="btn-submit-edit">수정</button>
                <button @click="cancelEdit" class="btn-cancel-edit">취소</button>
              </div>
            </div>
            <!-- View Mode -->
            <p v-else class="comment-text">{{ comment.content }}</p>

            <div class="comment-actions" v-if="editingCommentId !== comment.id">
              <button @click="startReply(comment)" class="btn-reply">답글</button>
              <button v-if="isCommentOwner(comment)" @click="startEdit(comment)" class="btn-edit-sm">수정</button>
              <button v-if="isCommentOwner(comment)" @click="deleteComment(comment.id)" class="btn-delete-sm">삭제</button>
            </div>
          </div>

          <!-- Reply Input -->
          <div v-if="replyingTo && (replyingTo.id === comment.id || (comment.children && comment.children.some(c => c.id === replyingTo.id)))" class="reply-input-area">
             <div class="reply-header">
                <span class="reply-target">@{{ replyingTo.userNickname }}</span> 님에게 답글 작성
             </div>
             <textarea v-model="replyContent" class="dark-input" placeholder="답글을 입력하세요..."></textarea>
             <div class="reply-actions">
                <button @click="submitReply" class="btn-submit-reply">등록</button>
                <button @click="cancelReply" class="btn-cancel-reply">취소</button>
             </div>
          </div>

          <!-- Children Comments -->
          <div v-if="comment.children && comment.children.length > 0" class="children-comments">
            <div v-for="child in comment.children" :key="child.id" class="comment-item child-comment">
              <div class="comment-header">
                <span class="comment-author">{{ child.userNickname }}</span>
                <span class="comment-date">{{ formatDate(child.createdAt) }}</span>
              </div>
              
              <!-- Edit Mode -->
              <div v-if="editingCommentId === child.id" class="edit-input-area">
                <textarea v-model="editContent" class="dark-input" rows="2"></textarea>
                <div class="edit-actions">
                  <button @click="updateComment(child)" class="btn-submit-edit">수정</button>
                  <button @click="cancelEdit" class="btn-cancel-edit">취소</button>
                </div>
              </div>
              <!-- View Mode -->
              <p v-else class="comment-text">
                <span v-if="getMention(child.content)" class="mention">{{ getMention(child.content) }}</span>
                {{ getContentBody(child.content) }}
              </p>

              <div class="comment-actions" v-if="editingCommentId !== child.id">
                <button @click="startReply(child)" class="btn-reply">답글</button>
                <button v-if="isCommentOwner(child)" @click="startEdit(child)" class="btn-edit-sm">수정</button>
                <button v-if="isCommentOwner(child)" @click="deleteComment(child.id)" class="btn-delete-sm">삭제</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="bottom-actions">
      <button @click="$router.push('/community')" class="btn-list">목록으로</button>
    </div>
  </div>
</template>

<script>
import api from '../services/api'
import { useAuthStore } from '../stores/auth'

export default {
  name: 'PostDetail',
  data() {
    return {
      post: null,
      comments: [],
      newComment: '',
      replyingTo: null,
      replyContent: '',
      editingCommentId: null,
      editContent: ''
    }
  },
  computed: {
    currentUser() {
      const authStore = useAuthStore()
      return authStore.user
    },
    isOwner() {
      return this.currentUser && this.post && (this.currentUser.id === this.post.userId || this.currentUser.role === 'ADMIN')
    }
  },
  async mounted() {
    await this.loadPost()
    await this.loadComments()
  },
  methods: {
    async loadPost() {
      try {
        const response = await api.getPost(this.$route.params.id)
        this.post = response.data
      } catch (error) {
        console.error('게시글 로드 실패:', error)
        alert('게시글을 불러오는데 실패했습니다.')
        this.$router.push('/community')
      }
    },
    async loadComments() {
      try {
        const response = await api.getCommentsByPostId(this.$route.params.id)
        this.comments = response.data
      } catch (error) {
        console.error('댓글 로드 실패:', error)
      }
    },
    async deletePost() {
      if (confirm('정말로 삭제하시겠습니까?')) {
        try {
          await api.deletePost(this.post.id)
          this.$router.push('/community')
        } catch (error) {
          console.error('삭제 실패:', error)
          alert('삭제에 실패했습니다.')
        }
      }
    },
    editPost() {
      this.$router.push(`/community/edit/${this.post.id}`)
    },
    async submitComment() {
      if (!this.currentUser) {
        alert('로그인이 필요합니다.')
        return
      }
      if (!this.newComment.trim()) return

      try {
        await api.createComment({
          postId: this.post.id,
          content: this.newComment
        })
        this.newComment = ''
        this.loadComments()
      } catch (error) {
        console.error('댓글 등록 실패:', error)
        alert('댓글 등록에 실패했습니다.')
      }
    },
    startReply(comment) {
      this.replyingTo = comment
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
      if (!this.replyContent.trim()) return

      const isNestedReply = !!this.replyingTo.parentId
      const parentId = isNestedReply ? this.replyingTo.parentId : this.replyingTo.id
      
      let content = this.replyContent
      if (isNestedReply) {
        content = `@${this.replyingTo.userNickname} ${content}`
      }

      try {
        await api.createComment({
          postId: this.post.id,
          content: content,
          parentId: parentId
        })
        this.cancelReply()
        this.loadComments()
      } catch (error) {
        console.error('답글 등록 실패:', error)
        alert('답글 등록에 실패했습니다.')
      }
    },
    async deleteComment(id) {
      if (confirm('댓글을 삭제하시겠습니까?')) {
        try {
          await api.deleteComment(id)
          this.loadComments()
        } catch (error) {
          console.error('댓글 삭제 실패:', error)
        }
      }
    },
    isCommentOwner(comment) {
      return this.currentUser && (this.currentUser.id === comment.userId || this.currentUser.role === 'ADMIN')
    },
    formatDate(dateString) {
      return new Date(dateString).toLocaleString('ko-KR')
    },
    getMention(content) {
      if (!content || !content.startsWith('@')) return null
      const spaceIndex = content.indexOf(' ')
      if (spaceIndex === -1) return content
      return content.substring(0, spaceIndex)
    },
    getContentBody(content) {
      if (!content) return ''
      if (content.startsWith('@')) {
        const spaceIndex = content.indexOf(' ')
        if (spaceIndex !== -1) {
          return content.substring(spaceIndex + 1)
        }
        return ''
      }
      return content
    },
    startEdit(comment) {
      this.editingCommentId = comment.id
      // 멘션 제거 후 내용만 가져오기
      this.editContent = this.getContentBody(comment.content)
    },
    cancelEdit() {
      this.editingCommentId = null
      this.editContent = ''
    },
    async updateComment(comment) {
      if (!this.editContent.trim()) return

      let content = this.editContent
      // 멘션 유지
      const mention = this.getMention(comment.content)
      if (mention) {
        content = `${mention} ${content}`
      }

      try {
        await api.updateComment(comment.id, {
          content: content
        })
        this.cancelEdit()
        this.loadComments()
      } catch (error) {
        console.error('댓글 수정 실패:', error)
        alert('댓글 수정에 실패했습니다.')
      }
    }
  }
}
</script>

<style scoped>
.post-detail-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  color: #fff;
}

.post-header {
  border-bottom: 1px solid #333;
  padding-bottom: 20px;
  margin-bottom: 30px;
}

.category-badge {
  display: inline-block;
  background-color: #3ea6ff;
  color: #0f0f0f;
  padding: 4px 8px;
  border-radius: 4px;
  font-weight: bold;
  font-size: 0.9rem;
  margin-bottom: 10px;
}

.post-title {
  font-size: 1.8rem;
  margin-bottom: 15px;
}

.post-meta {
  color: #aaa;
  font-size: 0.9rem;
}

.separator {
  margin: 0 10px;
  color: #444;
}

.post-content {
  min-height: 200px;
  line-height: 1.6;
  font-size: 1.1rem;
  white-space: pre-wrap;
  margin-bottom: 50px;
  color: #000;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
}

.comments-section {
  background-color: #1e1e1e;
  padding: 20px;
  border-radius: 8px;
}

.section-title {
  font-size: 1.2rem;
  margin-bottom: 20px;
  border-bottom: 1px solid #333;
  padding-bottom: 10px;
}

.dark-input {
  width: 100%;
  background-color: #2a2a2a;
  border: 1px solid #444;
  color: #fff;
  padding: 10px;
  border-radius: 4px;
  resize: none;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
  margin-bottom: 30px;
}

.btn-submit-comment {
  background-color: #3ea6ff;
  color: #0f0f0f;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  font-weight: bold;
  cursor: pointer;
}

.comment-item {
  padding: 15px 0;
  border-bottom: 1px solid #333;
}

.comment-header {
  margin-bottom: 6px;
}

.comment-author {
  font-weight: bold;
  margin-right: 10px;
}

.comment-date {
  font-size: 0.8rem;
  color: #777;
}

.comment-text {
  color: #ddd;
  line-height: 1.4;
}

.comment-actions {
  margin-top: 8px;
}

.btn-reply, .btn-delete-sm, .btn-edit-sm {
  background: none;
  border: none;
  color: #777;
  font-size: 0.8rem;
  cursor: pointer;
  padding: 0;
  margin-right: 10px;
}

.btn-reply:hover, .btn-delete-sm:hover, .btn-edit-sm:hover {
  color: #aaa;
}

.edit-input-area {
  margin: 10px 0;
}

.edit-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 5px;
}

.btn-submit-edit {
  background-color: #4CAF50;
  color: white;
  border: none;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 0.8rem;
  cursor: pointer;
}

.btn-cancel-edit {
  background: none;
  border: 1px solid #555;
  color: #ccc;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 0.8rem;
  cursor: pointer;
}

.children-comments {
  margin-left: 40px;
  border-left: 2px solid #333;
  padding-left: 15px;
}

.mention {
  color: #3ea6ff;
  font-weight: bold;
  margin-right: 5px;
}

.reply-input-area {
  margin: 10px 0 10px 40px;
  background-color: #252525;
  padding: 15px;
  border-radius: 4px;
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

.reply-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 10px;
}

.btn-submit-reply {
  background-color: #3ea6ff;
  color: #0f0f0f;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  font-weight: bold;
  cursor: pointer;
  font-size: 0.9rem;
}

.btn-cancel-reply {
  background: none;
  border: 1px solid #555;
  color: #fff;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
}

.bottom-actions {
  margin-top: 30px;
  text-align: center;
}

.btn-list {
  background-color: #444;
  color: #fff;
  border: none;
  padding: 10px 30px;
  border-radius: 4px;
  cursor: pointer;
}

.post-actions {
    float: right;
    margin-top: -30px;
    margin-bottom: 10px;
}

.btn-delete {
    background-color: #ff4d4d;
    color: white;
    border: none;
    padding: 5px 10px;
    border-radius: 4px;
    cursor: pointer;
}

.btn-edit {
    background-color: #4CAF50;
    color: white;
    border: none;
    padding: 5px 10px;
    border-radius: 4px;
    cursor: pointer;
    margin-right: 10px;
}
</style>
