<template>
  <div class="user-list">
    <h2>회원 목록</h2>
    
    <button @click="showCreateForm = true" class="btn btn-primary mb-3">회원 등록</button>
    
    <!-- 회원 등록 폼 -->
    <div v-if="showCreateForm" class="card mb-4">
      <div class="card-header">
        <h5>회원 등록</h5>
      </div>
      <div class="card-body">
        <div class="mb-3">
          <label class="form-label">사용자명</label>
          <input v-model="newUser.username" type="text" class="form-control">
        </div>
        <div class="mb-3">
          <label class="form-label">비밀번호</label>
          <input v-model="newUser.password" type="password" class="form-control">
        </div>
        <div class="mb-3">
          <label class="form-label">이메일</label>
          <input v-model="newUser.email" type="email" class="form-control">
        </div>
        <div class="mb-3">
          <label class="form-label">닉네임</label>
          <input v-model="newUser.nickname" type="text" class="form-control">
        </div>
        <div class="mb-3">
          <label class="form-label">전화번호</label>
          <input v-model="newUser.phone" type="text" class="form-control">
        </div>
        <button @click="createUser" class="btn btn-success me-2">등록</button>
        <button @click="showCreateForm = false" class="btn btn-secondary">취소</button>
      </div>
    </div>
    
    <!-- 회원 목록 -->
    <div class="table-responsive">
      <table class="table table-striped">
        <thead>
          <tr>
            <th>ID</th>
            <th>사용자명</th>
            <th>이메일</th>
            <th>닉네임</th>
            <th>전화번호</th>
            <th>관리</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.email }}</td>
            <td>{{ user.nickname }}</td>
            <td>{{ user.phone }}</td>
            <td>
              <button @click="editUser(user)" class="btn btn-sm btn-warning me-2">수정</button>
              <button 
                @click="deleteUser(user.id)" 
                class="btn btn-sm btn-danger"
                :disabled="user.username === 'admin'"
                :title="user.username === 'admin' ? '관리자 계정은 삭제할 수 없습니다' : ''">
                삭제
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    
    <div v-if="users.length === 0" class="alert alert-info">
      등록된 회원이 없습니다.
    </div>
    
    <!-- 회원 수정 모달 -->
    <div v-if="editingUser" class="modal d-block" tabindex="-1" style="background-color: rgba(0,0,0,0.5);">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">닉네임 수정 (관리자)</h5>
            <button type="button" class="btn-close" @click="editingUser = null"></button>
          </div>
          <div class="modal-body">
            <div class="mb-3">
              <label class="form-label">사용자명</label>
              <input v-model="editingUser.username" type="text" class="form-control" disabled>
            </div>
            <div class="mb-3">
              <label class="form-label">이메일</label>
              <input v-model="editingUser.email" type="email" class="form-control" disabled>
            </div>
            <div class="mb-3">
              <label class="form-label">닉네임 *</label>
              <input v-model="editingUser.nickname" type="text" class="form-control" placeholder="닉네임을 입력하세요">
              <small class="text-muted">관리자는 닉네임만 수정할 수 있습니다.</small>
            </div>
            <div class="mb-3">
              <label class="form-label">전화번호</label>
              <input v-model="editingUser.phone" type="text" class="form-control" disabled>
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="editingUser = null">취소</button>
            <button type="button" class="btn btn-primary" @click="updateUser">저장</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const showCreateForm = ref(false)
const newUser = ref({
  username: '',
  password: '',
  email: '',
  nickname: '',
  phone: ''
})
const editingUser = ref(null)

const users = computed(() => userStore.users)

onMounted(async () => {
  await loadUsers()
})

const loadUsers = async () => {
  const result = await userStore.fetchUsers()
  if (!result.success) {
    alert('회원 목록을 불러오는데 실패했습니다.')
  }
}

const createUser = async () => {
  if (!newUser.value.username || !newUser.value.password || !newUser.value.email) {
    alert('필수 정보를 입력해주세요.')
    return
  }
  
  // UserStore에는 createUser가 없으므로 직접 API 호출하고 목록 갱신
  // 또는 api.js를 통해 직접 호출
  try {
    const api = (await import('@/services/api')).default
    await api.createUser(newUser.value)
    alert('회원이 등록되었습니다.')
    showCreateForm.value = false
    newUser.value = { username: '', password: '', email: '', nickname: '', phone: '' }
    await loadUsers()
  } catch (error) {
    console.error('회원 등록 실패:', error)
    alert('회원 등록에 실패했습니다.')
  }
}

const editUser = (user) => {
  editingUser.value = { ...user }
}

const updateUser = async () => {
  const result = await userStore.updateUser(editingUser.value.username, editingUser.value)
  
  if (result.success) {
    alert(result.message)
    editingUser.value = null
    await loadUsers()
  } else {
    alert('회원 정보 수정에 실패했습니다.')
  }
}

const deleteUser = async (userId) => {
  if (!confirm('회원을 삭제하시겠습니까?')) {
    return
  }
  
  // userId로 username 찾기
  const user = users.value.find(u => u.id === userId)
  if (!user) {
    alert('회원을 찾을 수 없습니다.')
    return
  }
  
  const result = await userStore.deleteUser(user.username)
  
  if (result.success) {
    alert(result.message)
    await loadUsers()
  } else {
    alert(result.message)
  }
}
</script>

<style scoped>
.modal {
  display: block;
}
</style>
