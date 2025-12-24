<template>
  <div class="container mt-5">
    <div class="row justify-content-center">
      <div class="col-md-6">
        <div class="card">
          <div class="card-header">
            <ul class="nav nav-tabs card-header-tabs">
              <li class="nav-item">
                <a class="nav-link" :class="{ active: !isSignup }" @click="isSignup = false" href="#">로그인</a>
              </li>
              <li class="nav-item">
                <a class="nav-link" :class="{ active: isSignup }" @click="isSignup = true" href="#">회원가입</a>
              </li>
            </ul>
          </div>
          <div class="card-body">
            <!-- 로그인 폼 -->
            <form v-if="!isSignup" @submit.prevent="login">
              <div class="mb-3">
                <label for="loginUsername" class="form-label">아이디</label>
                <input type="text" class="form-control" id="loginUsername" v-model="loginForm.username" required>
              </div>
              <div class="mb-3">
                <label for="loginPassword" class="form-label">비밀번호</label>
                <input type="password" class="form-control" id="loginPassword" v-model="loginForm.password" required>
              </div>
              <button type="submit" class="btn btn-primary w-100">로그인</button>
            </form>

            <!-- 회원가입 폼 -->
            <form v-else @submit.prevent="signup">
              <div class="mb-3">
                <label for="signupUsername" class="form-label">아이디</label>
                <input type="text" class="form-control" id="signupUsername" v-model="signupForm.username" required>
              </div>
              <div class="mb-3">
                <label for="signupPassword" class="form-label">비밀번호</label>
                <input type="password" class="form-control" id="signupPassword" v-model="signupForm.password" required>
              </div>
              <div class="mb-3">
                <label for="signupEmail" class="form-label">이메일</label>
                <input type="email" class="form-control" id="signupEmail" v-model="signupForm.email" required>
              </div>
              <div class="mb-3">
                <label for="signupNickname" class="form-label">닉네임</label>
                <input type="text" class="form-control" id="signupNickname" v-model="signupForm.nickname">
              </div>
              <button type="submit" class="btn btn-primary w-100">회원가입</button>
            </form>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const isSignup = ref(false)
const loginForm = ref({
  username: '',
  password: ''
})
const signupForm = ref({
  username: '',
  password: '',
  email: '',
  nickname: ''
})

const login = async () => {
  const result = await authStore.login(loginForm.value)
  
  if (result.success) {
    alert(result.message || '로그인 성공!')
    // redirect 쿼리 파라미터가 있으면 해당 페이지로, 없으면 /videos로 이동
    const redirectPath = route.query.redirect || '/videos'
    router.push(redirectPath)
  } else {
    alert('로그인 실패: ' + result.message)
  }
}

const signup = async () => {
  const signupData = { ...signupForm.value }
  const result = await authStore.signup(signupData)
  
  if (result.success) {
    alert(result.message || '회원가입 성공!')
    
    // 회원가입 성공 시 자동 로그인
    const loginResult = await authStore.login({
      username: signupData.username,
      password: signupData.password
    })
    
    if (loginResult.success) {
      // redirect 쿼리 파라미터가 있으면 해당 페이지로, 없으면 /videos로 이동
      const redirectPath = route.query.redirect || '/videos'
      router.push(redirectPath)
    } else {
      // 자동 로그인 실패 시 로그인 탭으로 전환
      isSignup.value = false
      loginForm.value.username = signupData.username
    }
    
    signupForm.value = { username: '', password: '', email: '', nickname: '' }
  } else {
    alert('회원가입 실패: ' + result.message)
  }
}
</script>

<style scoped>
.nav-link {
  cursor: pointer;
}
</style>
