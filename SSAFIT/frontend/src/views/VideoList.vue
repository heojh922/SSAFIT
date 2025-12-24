<template>
  <div class="container mt-4">
    <!-- 영상/커뮤니티 탭 및 영상 추가 버튼 -->
    <div class="d-flex justify-content-between align-items-center mb-4">
      <div class="btn-group" role="group">
        <button type="button" class="btn btn-primary">영상</button>
        <button type="button" class="btn btn-primary" style="opacity: 0.5;" @click="goToCommunity">커뮤니티</button>
      </div>
      <button @click="handleAddVideoClick" class="btn btn-success">
        ➕ 영상 추가
      </button>
    </div>

    <!-- 영상 추가 폼 -->
    <div v-if="showAddForm" class="card mb-4">
      <div class="card-header bg-success text-white">
        <h5 class="mb-0">새 운동 영상 추가</h5>
      </div>
      <div class="card-body">
        <!-- 추가 방법 선택 탭 -->
        <ul class="nav nav-tabs mb-3">
          <li class="nav-item">
            <button 
              :class="['nav-link', { 'active': addMethod === 'link' }]"
              @click="addMethod = 'link'">
              🔗 링크로 추가
            </button>
          </li>
          <li class="nav-item">
            <button 
              :class="['nav-link', { 'active': addMethod === 'search' }]"
              @click="addMethod = 'search'">
              🔍 검색으로 추가
            </button>
          </li>
        </ul>

        <!-- 링크로 추가 -->
        <div v-if="addMethod === 'link'">
          <div class="mb-3">
            <label class="form-label">유튜브 영상 링크 *</label>
            <input 
              v-model="newVideo.youtubeUrl" 
              @input="extractYoutubeId"
              type="text" 
              class="form-control" 
              placeholder="https://www.youtube.com/watch?v=VIDEO_ID 또는 https://youtu.be/VIDEO_ID">
            <small class="text-muted">유튜브 영상의 전체 URL을 입력해주세요.</small>
          </div>
          
          <div v-if="newVideo.youtubeId" class="mb-3">
            <label class="form-label">미리보기</label>
            <div class="ratio ratio-16x9">
              <iframe 
                :src="`https://www.youtube.com/embed/${newVideo.youtubeId}`"
                allowfullscreen>
              </iframe>
            </div>
          </div>

          <div class="mb-3">
            <label class="form-label">제목 *</label>
            <input v-model="newVideo.title" type="text" class="form-control" placeholder="영상 제목을 입력하세요">
          </div>

          <div class="mb-3">
            <label class="form-label">설명</label>
            <textarea v-model="newVideo.description" class="form-control" rows="3" placeholder="영상 설명을 입력하세요"></textarea>
          </div>

          <div class="row">
            <div class="col-md-4 mb-3">
              <label class="form-label">운동 종목</label>
              <select v-model="newVideo.exercise" class="form-select">
                <option value="">선택하세요</option>
                <option v-for="ex in allExercises" :key="ex" :value="ex">{{ ex }}</option>
              </select>
            </div>

            <div class="col-md-4 mb-3">
              <label class="form-label">운동 부위</label>
              <select v-model="newVideo.part" class="form-select">
                <option value="">선택하세요</option>
                <option disabled>----------</option>
                <option value="전신">전신</option>
                <option value="상체">상체</option>
                <option value="하체">하체</option>
                <option disabled>----------</option>
                <option value="어깨">어깨</option>
                <option value="팔">팔</option>
                <option value="가슴">가슴</option>
                <option value="복부">복부</option>
                <option value="허리">허리</option>
                <option value="등">등</option>
                <option value="다리">다리</option>
              </select>
            </div>

            <div class="col-md-4 mb-3">
              <label class="form-label">채널명</label>
              <input :value="currentUser?.nickname || currentUser?.username" type="text" class="form-control" readonly>
            </div>
          </div>

          <div class="mb-3">
            <label class="form-label">썸네일 URL (선택사항)</label>
            <input v-model="newVideo.thumbnailUrl" type="text" class="form-control" placeholder="직접 입력하지 않으면 유튜브 기본 썸네일 사용">
            <small class="text-muted">비워두면 자동으로 유튜브 썸네일이 사용됩니다.</small>
          </div>
        </div>

        <!-- 검색으로 추가 -->
        <div v-if="addMethod === 'search'">
          <div class="mb-3">
            <label class="form-label">유튜브 영상 검색 *</label>
            <div class="input-group">
              <input 
                v-model="youtubeSearchKeyword" 
                @keyup.enter="searchYouTubeVideos"
                type="text" 
                class="form-control" 
                placeholder="검색할 키워드를 입력하세요 (제목, 채널명 등)">
              <button @click="searchYouTubeVideos" class="btn btn-primary" :disabled="!youtubeSearchKeyword">
                🔍 검색
              </button>
            </div>
          </div>

          <div v-if="isSearchingYouTube" class="text-center my-4">
            <div class="spinner-border text-primary" role="status">
              <span class="visually-hidden">검색 중...</span>
            </div>
            <p class="mt-2">YouTube에서 검색 중...</p>
          </div>

          <div v-if="youtubeSearchResults.length > 0" class="youtube-search-results">
            <p class="text-muted mb-2">검색 결과를 클릭하여 선택하세요:</p>
            <div class="row g-2" style="max-height: 400px; overflow-y: auto;">
              <div 
                v-for="result in youtubeSearchResults" 
                :key="result.youtubeId"
                class="col-md-6">
                <div 
                  :class="['card youtube-result-card', { 'selected': selectedYouTubeVideo?.youtubeId === result.youtubeId }]"
                  @click="selectYouTubeVideo(result)"
                  style="cursor: pointer;">
                  <img :src="result.thumbnailUrl" class="card-img-top" :alt="result.title">
                  <div class="card-body p-2">
                    <p class="card-title small mb-0 text-truncate" :title="result.title">{{ result.title }}</p>
                    <p class="card-text text-muted" style="font-size: 0.75rem;">{{ result.channelName }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div v-if="selectedYouTubeVideo" class="mt-3 p-3 bg-light rounded">
            <h6>선택된 영상:</h6>
            <div class="mb-3">
              <label class="form-label">제목 *</label>
              <input v-model="selectedYouTubeVideo.title" type="text" class="form-control">
            </div>

            <div class="mb-3">
              <label class="form-label">설명</label>
              <textarea v-model="selectedYouTubeVideo.description" class="form-control" rows="3"></textarea>
            </div>

            <div class="row">
              <div class="col-md-4 mb-3">
                <label class="form-label">운동 종목</label>
                <select v-model="selectedYouTubeVideo.exercise" class="form-select">
                  <option value="">선택하세요</option>
                  <option v-for="ex in allExercises" :key="ex" :value="ex">{{ ex }}</option>
                </select>
              </div>

              <div class="col-md-4 mb-3">
                <label class="form-label">운동 부위</label>
                <select v-model="selectedYouTubeVideo.part" class="form-select">
                  <option value="">선택하세요</option>
                  <option disabled>----------</option>
                  <option value="전신">전신</option>
                  <option value="상체">상체</option>
                  <option value="하체">하체</option>
                  <option disabled>----------</option>
                  <option value="어깨">어깨</option>
                  <option value="팔">팔</option>
                  <option value="가슴">가슴</option>
                  <option value="복부">복부</option>
                  <option value="허리">허리</option>
                  <option value="등">등</option>
                  <option value="다리">다리</option>
                </select>
              </div>

              <div class="col-md-4 mb-3">
                <label class="form-label">채널명</label>
                <input :value="currentUser?.nickname || currentUser?.username" type="text" class="form-control" readonly>
              </div>
            </div>
          </div>
        </div>

        <div class="d-flex gap-2 mt-3">
          <button @click="addVideo" class="btn btn-success" :disabled="!isFormValid">
            ✅ 영상 추가
          </button>
          <button @click="cancelAdd" class="btn btn-secondary">
            ❌ 취소
          </button>
        </div>
      </div>
    </div>
    
    <!-- 검색창 -->
    <div class="row mb-3">
      <div class="col-md-6">
        <div class="input-group">
          <input 
            v-model="searchKeyword" 
            @keyup.enter="searchVideos"
            type="text" 
            class="form-control" 
            placeholder="영상 제목 검색...">
          <button @click="searchVideos" class="btn btn-primary">검색</button>
        </div>
      </div>
    </div>
    
    <div class="row g-4">
      <div class="col-md-3" v-for="video in videos" :key="video.id">
        <div class="card h-100 video-card">
          <div @click="goToDetail(video.id)" style="cursor: pointer;">
            <img :src="video.thumbnailUrl || 'https://via.placeholder.com/320x180'" class="card-img-top" :alt="video.title">
            <div class="card-body p-2">
              <p class="card-title small mb-0 text-truncate" :title="video.title">{{ video.title }}</p>
              <p class="card-text text-muted" style="font-size: 0.75rem;">{{ video.channelName }}</p>
            </div>
          </div>
          <div v-if="currentUser && currentUser.id === video.userId" class="card-footer p-2 bg-light">
            <div class="d-flex gap-1">
              <button @click="editVideoInList(video)" class="btn btn-sm btn-warning flex-grow-1">수정</button>
              <button @click="deleteVideoInList(video.id)" class="btn btn-sm btn-danger flex-grow-1">삭제</button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="videos.length === 0" class="text-center mt-5">
      <p class="text-muted">등록된 영상이 없습니다.</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useVideoStore } from '@/stores/video'
import api from '@/services/api'
import { EXERCISES } from '@/constants/exercises'

const router = useRouter()
const authStore = useAuthStore()
const videoStore = useVideoStore()

const allExercises = EXERCISES

const searchKeyword = ref('')
const showAddForm = ref(false)
const addMethod = ref('link') // 'link' 또는 'search'
const youtubeSearchKeyword = ref('')
const youtubeSearchResults = ref([])
const selectedYouTubeVideo = ref(null)
const isSearchingYouTube = ref(false)
const isLoadingVideos = ref(false)

const newVideo = ref({
  youtubeUrl: '',
  youtubeId: '',
  title: '',
  description: '',
  part: '',
  channelName: '',
  thumbnailUrl: '',
  exercise: ''
})

const isFormValid = computed(() => {
  if (addMethod.value === 'link') {
    return newVideo.value.youtubeId && newVideo.value.title
  } else {
    return selectedYouTubeVideo.value && selectedYouTubeVideo.value.title
  }
})

const videos = computed(() => videoStore.videos)
const isLoggedIn = computed(() => authStore.isLoggedIn)
const currentUser = computed(() => authStore.user)

onMounted(async () => {
  await loadVideos()
  
  // 챗봇에서 전달된 영상 정보 확인
  const route = router.currentRoute.value
  if (route.query.videoId && route.query.title) {
    // 쿼리 파라미터에서 영상 정보 가져오기
    showAddForm.value = true
    addMethod.value = 'link'
    newVideo.value = {
      youtubeUrl: `https://www.youtube.com/watch?v=${route.query.videoId}`,
      youtubeId: route.query.videoId,
      title: route.query.title,
      channelName: route.query.channelTitle || '',
      description: '',
      part: '',
      thumbnailUrl: `https://img.youtube.com/vi/${route.query.videoId}/mqdefault.jpg`
    }
    // URL에서 쿼리 파라미터 제거
    router.replace({ name: 'VideoList' })
  }
  
  // 로그인 후 sessionStorage에 저장된 영상 정보 확인
  const pendingVideo = sessionStorage.getItem('pendingVideoAdd')
  if (pendingVideo && isLoggedIn.value) {
    const videoData = JSON.parse(pendingVideo)
    showAddForm.value = true
    addMethod.value = 'link'
    newVideo.value = {
      youtubeUrl: `https://www.youtube.com/watch?v=${videoData.videoId}`,
      youtubeId: videoData.videoId,
      title: videoData.title,
      channelName: videoData.channelTitle || '',
      description: '',
      part: '',
      thumbnailUrl: `https://img.youtube.com/vi/${videoData.videoId}/mqdefault.jpg`
    }
    sessionStorage.removeItem('pendingVideoAdd')
  }
})

// DB에서 모든 영상 로드 (youtube.json + videos.json이 모두 DB에 저장되어 있음)
const loadVideos = async () => {
  isLoadingVideos.value = true
  try {
    console.log('DB에서 영상 로드 시작...')
    
    const response = await api.getVideos()
    const dbVideos = response.data || []
    
    videoStore.videos = dbVideos
    console.log(`영상 로드 성공: ${dbVideos.length}개`)
    
  } catch (error) {
    console.error('영상 로드 실패:', error)
    console.error('에러 상세:', error.message, error.stack)
    alert('영상을 불러오는데 실패했습니다.\n\n서버 연결을 확인해주세요.')
    videoStore.videos = []
  } finally {
    isLoadingVideos.value = false
  }
}

// 기존 함수명 호환을 위한 별칭
const loadYouTubeWorkoutVideos = loadVideos

// YouTube 영상 검색 (영상 추가용 - API 사용)
const searchYouTubeVideos = async () => {
  if (!youtubeSearchKeyword.value.trim()) {
    alert('검색 키워드를 입력해주세요.')
    return
  }

  isSearchingYouTube.value = true
  try {
    const response = await api.searchYouTubeVideos(youtubeSearchKeyword.value, 10)
    youtubeSearchResults.value = response.data || []
    
    if (youtubeSearchResults.value.length === 0) {
      alert('검색 결과가 없습니다.')
    }
  } catch (error) {
    console.error('YouTube 검색 실패:', error)
    alert('YouTube 검색에 실패했습니다.')
  } finally {
    isSearchingYouTube.value = false
  }
}

// YouTube 검색 결과에서 영상 선택
const selectYouTubeVideo = (video) => {
  selectedYouTubeVideo.value = {
    youtubeId: video.youtubeId,
    title: video.title,
    description: video.description,
    channelName: video.channelName,
    thumbnailUrl: video.thumbnailUrl,
    part: '기타',
    exercise: ''
  }
}

const extractYoutubeId = () => {
  const url = newVideo.value.youtubeUrl
  let videoId = ''
  
  // https://www.youtube.com/watch?v=VIDEO_ID 형식
  const match1 = url.match(/[?&]v=([^&]+)/)
  if (match1) {
    videoId = match1[1]
  }
  
  // https://youtu.be/VIDEO_ID 형식
  const match2 = url.match(/youtu\.be\/([^?]+)/)
  if (match2) {
    videoId = match2[1]
  }
  
  // https://www.youtube.com/embed/VIDEO_ID 형식
  const match3 = url.match(/youtube\.com\/embed\/([^?]+)/)
  if (match3) {
    videoId = match3[1]
  }
  
  newVideo.value.youtubeId = videoId
  
  // 썸네일이 비어있으면 자동으로 유튜브 썸네일 설정
  if (videoId && !newVideo.value.thumbnailUrl) {
    newVideo.value.thumbnailUrl = `https://i.ytimg.com/vi/${videoId}/hqdefault.jpg`
  }
}

const addVideo = async () => {
  if (!isFormValid.value) {
    alert('필수 항목을 입력해주세요.')
    return
  }

  let videoData
  const channelName = currentUser.value?.nickname || currentUser.value?.username || 'Unknown'

  if (addMethod.value === 'link') {
    videoData = {
      youtubeId: newVideo.value.youtubeId,
      title: newVideo.value.title,
      description: newVideo.value.description,
      part: newVideo.value.part || '기타',
      exercise: newVideo.value.exercise || '',
      channelName: channelName,
      thumbnailUrl: newVideo.value.thumbnailUrl
    }
  } else {
    videoData = {
      youtubeId: selectedYouTubeVideo.value.youtubeId,
      title: selectedYouTubeVideo.value.title,
      description: selectedYouTubeVideo.value.description,
      part: selectedYouTubeVideo.value.part || '기타',
      exercise: selectedYouTubeVideo.value.exercise || '',
      channelName: channelName,
      thumbnailUrl: selectedYouTubeVideo.value.thumbnailUrl
    }
  }

  const result = await videoStore.createVideo(videoData)
  
  if (result.success) {
    alert('영상이 추가되었습니다!')
    cancelAdd()
    await loadYouTubeWorkoutVideos()
  } else {
    alert('영상 추가에 실패했습니다: ' + result.message)
  }
}

const cancelAdd = () => {
  showAddForm.value = false
  addMethod.value = 'link'
  youtubeSearchKeyword.value = ''
  youtubeSearchResults.value = []
  selectedYouTubeVideo.value = null
  newVideo.value = {
    youtubeUrl: '',
    youtubeId: '',
    title: '',
    description: '',
    part: '',
    channelName: '',
    thumbnailUrl: '',
    exercise: ''
  }
}

// 로컬 검색 (youtube.json + DB 영상에서 검색, YouTube API 사용 안함)
const searchVideos = async () => {
  if (searchKeyword.value.trim()) {
    isLoadingVideos.value = true
    try {
      // 전체 영상 데이터 다시 로드
      await loadYouTubeWorkoutVideos()
      
      // 로컬 필터링: 제목, 채널명, 설명에서 검색
      const keyword = searchKeyword.value.toLowerCase().trim()
      const filteredVideos = videoStore.videos.filter(video => {
        const title = (video.title || '').toLowerCase()
        const channelName = (video.channelName || '').toLowerCase()
        const description = (video.description || '').toLowerCase()
        
        return title.includes(keyword) || 
               channelName.includes(keyword) || 
               description.includes(keyword)
      })
      
      videoStore.videos = filteredVideos
      
      if (filteredVideos.length === 0) {
        alert(`'${searchKeyword.value}' 검색 결과가 없습니다.`)
      } else {
        console.log(`'${searchKeyword.value}' 검색 결과: ${filteredVideos.length}개`)
      }
    } catch (error) {
      console.error('검색 실패:', error)
      alert('검색에 실패했습니다.')
    } finally {
      isLoadingVideos.value = false
    }
  } else {
    // 검색어가 비어있으면 전체 영상 로드
    await loadYouTubeWorkoutVideos()
  }
}

const goToDetail = (id) => {
  router.push(`/videos/${id}`)
}

const handleAddVideoClick = () => {
  if (!isLoggedIn.value) {
    if (confirm('로그인이 필요합니다.\n로그인 페이지로 이동하시겠습니까?')) {
      // 확인 클릭 시 로그인 페이지로 이동하며 redirect 파라미터 추가
      router.push('/auth?redirect=/videos')
    }
    // 취소 클릭 시 아무 동작 안함 (현재 페이지에 머무름)
  } else {
    // 로그인 상태일 때는 바로 영상 추가 폼 표시
    showAddForm.value = true
  }
}

const goToCommunity = () => {
  router.push('/community')
}

const editVideoInList = (video) => {
  router.push(`/videos/${video.id}`)
}

const deleteVideoInList = async (videoId) => {
  if (!confirm('정말로 이 영상을 삭제하시겠습니까?')) {
    return
  }

  const result = await videoStore.deleteVideo(videoId)
  
  if (result.success) {
    alert('영상이 삭제되었습니다.')
    await loadYouTubeWorkoutVideos()
  } else {
    alert('영상 삭제에 실패했습니다: ' + result.message)
  }
}
</script>

<style scoped>
.video-card {
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.video-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.2);
}

.card-img-top {
  height: 180px;
  object-fit: cover;
}

.text-truncate {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.youtube-result-card {
  transition: all 0.2s;
}

.youtube-result-card:hover {
  transform: scale(1.02);
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}

.youtube-result-card.selected {
  border: 2px solid #198754;
  background-color: #f0f9f4;
}

.nav-tabs .nav-link {
  cursor: pointer;
  border: none;
  color: #6c757d;
}

.nav-tabs .nav-link.active {
  color: #198754;
  font-weight: bold;
  border-bottom: 2px solid #198754;
}
</style>
