import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import VideoList from '../views/VideoList.vue'
import VideoDetail from '../views/VideoDetail.vue'
import UserList from '../views/UserList.vue'
import Auth from '../views/Auth.vue'
import ReviewManagement from '../views/ReviewManagement.vue'
import UserProfile from '../views/UserProfile.vue'
import PublicProfile from '../views/PublicProfile.vue'
import MySettings from '../views/MySettings.vue'
import Schedule from '../views/Schedule.vue'
import Map from '../views/Map.vue'
import WorkoutStats from '../views/WorkoutStats.vue'
import Community from '../views/Community.vue'
import PostCreate from '../views/PostCreate.vue'
import PostDetail from '../views/PostDetail.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: { requiresAuth: false }
  },
  {
    path: '/community',
    name: 'Community',
    component: Community,
    meta: { requiresAuth: false }
  },
  {
    path: '/community/write',
    name: 'PostCreate',
    component: PostCreate,
    meta: { requiresAuth: true }
  },
  {
    path: '/community/edit/:id',
    name: 'PostEdit',
    component: PostCreate,
    meta: { requiresAuth: true }
  },
  {
    path: '/community/:id',
    name: 'PostDetail',
    component: PostDetail,
    meta: { requiresAuth: false }
  },
  {
    path: '/videos',
    name: 'VideoList',
    component: VideoList,
    meta: { requiresAuth: false }
  },
  {
    path: '/videos/:id',
    name: 'VideoDetail',
    component: VideoDetail,
    meta: { requiresAuth: false }
  },
  {
    path: '/users',
    name: 'UserList',
    component: UserList,
    meta: { requiresAuth: true, requiresAdmin: true }
  },
  {
    path: '/auth',
    name: 'Auth',
    component: Auth,
    meta: { requiresAuth: false, guestOnly: true }
  },
  {
    path: '/reviews',
    name: 'ReviewManagement',
    component: ReviewManagement,
    meta: { requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'UserProfile',
    component: UserProfile,
    meta: { requiresAuth: true }
  },
  {
    path: '/profile/:id',
    name: 'PublicProfile',
    component: PublicProfile,
    meta: { requiresAuth: false }
  },
  {
    path: '/settings',
    name: 'MySettings',
    component: MySettings,
    meta: { requiresAuth: true }
  },
  {
    path: '/schedule',
    name: 'Schedule',
    component: Schedule,
    meta: { requiresAuth: true }
  },
  {
    path: '/map',
    name: 'Map',
    component: Map,
    meta: { requiresAuth: false }
  },
  {
    path: '/workout-stats',
    name: 'WorkoutStats',
    component: WorkoutStats,
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

// Navigation Guard
router.beforeEach(async (to, from, next) => {
  // Pinia store는 라우터 가드 내에서 동적으로 import
  const { useAuthStore } = await import('@/stores/auth')
  const authStore = useAuthStore()

  // 세션 확인 (로그인된 사용자는 매번, 비로그인 사용자는 첫 방문 시에만)
  if (authStore.isLoggedIn) {
    // 로그인된 사용자는 페이지 이동 시마다 세션 갱신 (닉네임 변경 등 실시간 반영)
    await authStore.checkSession()
  } else if (!sessionStorage.getItem('sessionChecked')) {
    // 비로그인 사용자는 첫 방문 시에만 세션 확인
    await authStore.checkSession()
    sessionStorage.setItem('sessionChecked', 'true')
  }

  const requiresAuth = to.meta.requiresAuth
  const requiresAdmin = to.meta.requiresAdmin
  const guestOnly = to.meta.guestOnly
  const isLoggedIn = authStore.isLoggedIn
  const isAdmin = authStore.isAdmin

  // 로그인한 사용자가 로그인 페이지에 접근하는 경우
  if (guestOnly && isLoggedIn) {
    console.log('[Router] 이미 로그인된 사용자입니다. 홈으로 이동합니다.')
    next({ name: 'Home' })
    return
  }

  // 인증이 필요한 페이지
  if (requiresAuth && !isLoggedIn) {
    console.log('[Router] 로그인이 필요합니다.')
    next({ name: 'Auth', query: { redirect: to.fullPath } })
    return
  }

  // 관리자 권한이 필요한 페이지
  if (requiresAdmin && !isAdmin) {
    console.log('[Router] 관리자 권한이 필요합니다.')
    alert('관리자만 접근할 수 있는 페이지입니다.')
    next({ name: 'Home' })
    return
  }

  next()
})

export default router
