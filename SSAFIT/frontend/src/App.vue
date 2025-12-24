<template>
  <div id="app">
    <nav class="navbar navbar-expand-lg navbar-light sticky-top">
      <div class="container">
        <router-link class="navbar-brand" to="/">SSAFIT</router-link>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
          <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarNav">
          <ul class="navbar-nav ms-auto">
            <li class="nav-item">
              <router-link class="nav-link" to="/">홈</router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/videos">영상</router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/map">지도</router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/schedule">스케줄</router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/workout-stats">운동 기록</router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/reviews">리뷰 관리</router-link>
            </li>
            <li class="nav-item" v-if="authStore.isAdmin">
              <router-link class="nav-link" to="/users">회원 관리</router-link>
            </li>
            <li class="nav-item">
              <router-link class="nav-link" to="/profile">회원정보관리</router-link>
            </li>
            <li class="nav-item" v-if="!authStore.isLoggedIn">
              <router-link class="nav-link" to="/auth">로그인</router-link>
            </li>
            <li class="nav-item dropdown" v-if="authStore.isLoggedIn">
              <a class="nav-link dropdown-toggle" href="#" id="navbarDropdown" role="button" data-bs-toggle="dropdown" aria-expanded="false">
                <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" fill="currentColor" class="bi bi-person-circle" viewBox="0 0 16 16">
                  <path d="M11 6a3 3 0 1 1-6 0 3 3 0 0 1 6 0z"/>
                  <path fill-rule="evenodd" d="M0 8a8 8 0 1 1 16 0A8 8 0 0 1 0 8zm8-7a7 7 0 0 0-5.468 11.37C3.242 11.226 4.805 10 8 10s4.757 1.225 5.468 2.37A7 7 0 0 0 8 1z"/>
                </svg>
              </a>
              <ul class="dropdown-menu dropdown-menu-end" aria-labelledby="navbarDropdown">
                <li><router-link class="dropdown-item" to="/settings">개인정보</router-link></li>
                <li><hr class="dropdown-divider"></li>
                <li><a class="dropdown-item" href="#" @click.prevent="handleLogout">로그아웃</a></li>
              </ul>
            </li>
          </ul>
        </div>
      </div>
    </nav>
    <div class="container mt-5 mb-5 main-content">
      <router-view />
    </div>

    <footer class="footer py-4 mt-auto text-center">
      <div class="container">
        <p class="mb-0 text-muted small">&copy; 2025 SSAFIT. All rights reserved.</p>
      </div>
    </footer>
    
    <!-- AI 챗봇 컴포넌트 (전역) -->
    <ChatBot />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import ChatBot from '@/components/ChatBot.vue'

const router = useRouter()
const authStore = useAuthStore()

onMounted(async () => {
  // 앱 시작 시 세션 확인
  await authStore.checkSession()
})

const handleLogout = async () => {
  const result = await authStore.logout()
  if (result.success) {
    alert(result.message)
    router.push('/')
  }
}
</script>

<style>
/* Global styles are imported in main.js */
.dropdown:hover .dropdown-menu {
  display: block;
  margin-top: 0;
}
</style>
