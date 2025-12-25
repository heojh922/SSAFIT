<template>
  <div class="container py-4 user-list-container">
    <!-- Header Section -->
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div>
        <h2 class="fw-bold mb-1">회원 관리</h2>
        <p class="text-muted mb-0">전체 회원 목록을 조회하고 관리합니다.</p>
      </div>
      <button @click="showCreateForm = true" class="btn btn-primary rounded-pill px-4 shadow-sm transition-all hover-translate">
        <i class="bi bi-person-plus-fill me-2"></i>회원 등록
      </button>
    </div>

    <!-- Create User Form (Collapsible Card) -->
    <div v-if="showCreateForm" class="card border-0 shadow-sm rounded-4 mb-4 overflow-hidden animate-slide-down">
      <div class="card-header bg-white border-0 pt-4 px-4 pb-0">
        <div class="d-flex justify-content-between align-items-center">
          <h5 class="fw-bold mb-0 text-primary">신규 회원 등록</h5>
          <button @click="showCreateForm = false" class="btn-close"></button>
        </div>
      </div>
      <div class="card-body p-4">
        <div class="row g-3">
          <div class="col-md-6">
            <label class="form-label fw-medium text-secondary small">사용자명</label>
            <input v-model="newUser.username" type="text" class="form-control bg-light border-0" placeholder="ID 입력">
          </div>
          <div class="col-md-6">
            <label class="form-label fw-medium text-secondary small">비밀번호</label>
            <input v-model="newUser.password" type="password" class="form-control bg-light border-0" placeholder="비밀번호 입력">
          </div>
          <div class="col-md-6">
            <label class="form-label fw-medium text-secondary small">이메일</label>
            <input v-model="newUser.email" type="email" class="form-control bg-light border-0" placeholder="example@ssafit.com">
          </div>
          <div class="col-md-6">
            <label class="form-label fw-medium text-secondary small">닉네임</label>
            <input v-model="newUser.nickname" type="text" class="form-control bg-light border-0" placeholder="닉네임 입력">
          </div>
          <div class="col-md-12">
            <label class="form-label fw-medium text-secondary small">전화번호</label>
            <input v-model="newUser.phone" type="text" class="form-control bg-light border-0" placeholder="010-0000-0000">
          </div>
        </div>
        <div class="d-flex justify-content-end mt-4 gap-2">
          <button @click="showCreateForm = false" class="btn btn-light rounded-pill px-4">취소</button>
          <button @click="createUser" class="btn btn-primary rounded-pill px-4 shadow-sm">등록하기</button>
        </div>
      </div>
    </div>

    <!-- User List Table -->
    <div class="card border-0 shadow-sm rounded-4 overflow-hidden">
      <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
          <thead class="bg-light">
            <tr>
              <th class="border-0 py-3 ps-4 text-secondary fw-medium small">ID</th>
              <th class="border-0 py-3 text-secondary fw-medium small">사용자명</th>
              <th class="border-0 py-3 text-secondary fw-medium small">이메일</th>
              <th class="border-0 py-3 text-secondary fw-medium small">닉네임</th>
              <th class="border-0 py-3 text-secondary fw-medium small">전화번호</th>
              <th class="border-0 py-3 pe-4 text-end text-secondary fw-medium small">관리</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id" class="transition-all">
              <td class="ps-4 py-3 text-muted small">#{{ user.id }}</td>
              <td class="py-3 fw-medium">{{ user.username }}</td>
              <td class="py-3 text-secondary">{{ user.email }}</td>
              <td class="py-3">
                <span class="badge bg-light text-dark border rounded-pill px-3 py-2 fw-normal">
                  {{ user.nickname }}
                </span>
              </td>
              <td class="py-3 text-secondary small">{{ user.phone }}</td>
              <td class="pe-4 py-3 text-end">
                <button @click="editUser(user)" class="btn btn-sm btn-outline-primary rounded-pill px-3 me-2 hover-shadow">
                  수정
                </button>
                <button 
                  @click="deleteUser(user.id)" 
                  class="btn btn-sm btn-outline-danger rounded-pill px-3 hover-shadow"
                  :disabled="user.username === 'admin'"
                  :title="user.username === 'admin' ? '관리자 계정은 삭제할 수 없습니다' : ''">
                  삭제
                </button>
              </td>
            </tr>
            <tr v-if="users.length === 0">
              <td colspan="6" class="text-center py-5 text-muted">
                <i class="bi bi-people fs-1 d-block mb-3 text-secondary opacity-50"></i>
                등록된 회원이 없습니다.
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Edit User Modal -->
    <div v-if="editingUser" class="modal-backdrop-custom" @click.self="editingUser = null">
      <div class="card border-0 shadow-lg rounded-4 custom-modal-width animate-scale-up">
        <div class="card-header bg-white border-0 pt-4 px-4 pb-0 d-flex justify-content-between align-items-center">
          <h5 class="fw-bold mb-0">회원 정보 수정</h5>
          <button type="button" class="btn-close" @click="editingUser = null"></button>
        </div>
        <div class="card-body p-4">
          <div class="alert alert-light border rounded-3 mb-4 d-flex align-items-center">
            <i class="bi bi-info-circle-fill text-primary me-2"></i>
            <small class="text-muted">관리자는 회원의 닉네임만 수정할 수 있습니다.</small>
          </div>
          
          <div class="mb-3">
            <label class="form-label fw-medium text-secondary small">사용자명</label>
            <input v-model="editingUser.username" type="text" class="form-control bg-light border-0 text-muted" disabled>
          </div>
          <div class="mb-3">
            <label class="form-label fw-medium text-secondary small">이메일</label>
            <input v-model="editingUser.email" type="email" class="form-control bg-light border-0 text-muted" disabled>
          </div>
          <div class="mb-3">
            <label class="form-label fw-medium text-secondary small">닉네임 <span class="text-danger">*</span></label>
            <input v-model="editingUser.nickname" type="text" class="form-control bg-white border" placeholder="닉네임을 입력하세요">
          </div>
          <div class="mb-3">
            <label class="form-label fw-medium text-secondary small">전화번호</label>
            <input v-model="editingUser.phone" type="text" class="form-control bg-light border-0 text-muted" disabled>
          </div>
        </div>
        <div class="card-footer bg-white border-0 px-4 pb-4 pt-0 d-flex justify-content-end gap-2">
          <button type="button" class="btn btn-light rounded-pill px-4" @click="editingUser = null">취소</button>
          <button type="button" class="btn btn-primary rounded-pill px-4 shadow-sm" @click="updateUser">저장하기</button>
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
.user-list-container {
  max-width: 1000px;
}

.hover-translate:hover {
  transform: translateY(-2px);
}

.hover-shadow:hover {
  box-shadow: 0 .125rem .25rem rgba(0,0,0,.075) !important;
}

.transition-all {
  transition: all 0.2s ease;
}

.animate-slide-down {
  animation: slideDown 0.3s ease-out;
}

@keyframes slideDown {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

.modal-backdrop-custom {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 1050;
  display: flex;
  justify-content: center;
  align-items: center;
  backdrop-filter: blur(2px);
}

.custom-modal-width {
  width: 90%;
  max-width: 500px;
}

.animate-scale-up {
  animation: scaleUp 0.2s ease-out;
}

@keyframes scaleUp {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1); }
}

/* Table Styles */
.table > :not(caption) > * > * {
  padding: 1rem 0.75rem;
  background-color: transparent;
  border-bottom-width: 1px;
  box-shadow: inset 0 0 0 9999px transparent;
}

.table tbody tr:hover {
  background-color: rgba(var(--bs-primary-rgb), 0.02);
}

.form-control:focus {
  box-shadow: none;
  border-color: var(--primary-color, #0d6efd);
  background-color: #fff;
}
</style>
