import axios from 'axios'

const API_URL = 'http://localhost:8080/api'

// axios 인스턴스 생성 및 설정
const apiClient = axios.create({
  baseURL: API_URL,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json'
  }
})

// Request Interceptor - 요청 전 처리
apiClient.interceptors.request.use(
  (config) => {
    // 요청 로깅 (개발 환경에서만)
    if (process.env.NODE_ENV === 'development') {
      console.log(`[API Request] ${config.method.toUpperCase()} ${config.url}`, config.data)
    }
    return config
  },
  (error) => {
    console.error('[API Request Error]', error)
    return Promise.reject(error)
  }
)

// Response Interceptor - 응답 후 처리
apiClient.interceptors.response.use(
  (response) => {
    // 응답 로깅 (개발 환경에서만)
    if (process.env.NODE_ENV === 'development') {
      console.log(`[API Response] ${response.config.method.toUpperCase()} ${response.config.url}`, response.data)
    }
    return response
  },
  (error) => {
    // 에러 응답 처리
    if (error.response) {
      // 서버가 응답을 반환한 경우 (4xx, 5xx)
      const status = error.response.status
      const message = error.response.data?.message || error.message
      
      console.error(`[API Error] ${status}: ${message}`)
      
      // 인증 에러 처리
      if (status === 401) {
        console.warn('인증이 필요합니다. 로그인 페이지로 이동합니다.')
        // 필요시 로그인 페이지로 리다이렉트
        // router.push('/auth')
      }
      
      // 권한 에러 처리
      if (status === 403) {
        console.warn('접근 권한이 없습니다.')
      }
      
      // 서버 에러 처리
      if (status >= 500) {
        console.error('서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요.')
      }
      
      error.message = message
    } else if (error.request) {
      // 요청은 전송되었으나 응답이 없는 경우
      console.error('[API Error] 서버로부터 응답이 없습니다.', error.request)
      error.message = '서버로부터 응답이 없습니다. 네트워크 연결을 확인해주세요.'
    } else {
      // 요청 설정 중 오류 발생
      console.error('[API Error] 요청 설정 오류:', error.message)
    }
    
    return Promise.reject(error)
  }
)

export default {
  // axios 메서드 직접 노출
  get(url, config) {
    return apiClient.get(url, config)
  },
  post(url, data, config) {
    return apiClient.post(url, data, config)
  },
  put(url, data, config) {
    return apiClient.put(url, data, config)
  },
  delete(url, config) {
    return apiClient.delete(url, config)
  },

  // Video API
  getVideos() {
    return apiClient.get('/videos')
  },
  getVideo(id) {
    return apiClient.get(`/videos/${id}`)
  },
  createVideo(video) {
    return apiClient.post('/videos', video)
  },
  updateVideo(id, video) {
    return apiClient.put(`/videos/${id}`, video)
  },
  deleteVideo(id) {
    return apiClient.delete(`/videos/${id}`)
  },
  getVideosByPart(part) {
    return apiClient.get(`/videos/part/${part}`)
  },
  searchVideos(keyword) {
    return apiClient.get('/videos/search', { params: { keyword } })
  },
  getPopularVideos() {
    return apiClient.get('/videos/popular')
  },
  getDefaultYouTubeVideos() {
    return apiClient.get('/videos/youtube/default')
  },
  searchYouTubeVideos(keyword, maxResults = 16) {
    return apiClient.get('/videos/youtube/search', { params: { keyword, maxResults } })
  },
  getYouTubeVideoDetails(videoId) {
    return apiClient.get(`/videos/youtube/details/${videoId}`)
  },

  // User API
  getUsers() {
    return apiClient.get('/users')
  },
  getUser(id) {
    return apiClient.get(`/users/${id}`)
  },
  createUser(user) {
    return apiClient.post('/users', user)
  },
  updateUser(id, user) {
    return apiClient.put(`/users/${id}`, user)
  },
  updateUserByUsername(username, user) {
    return apiClient.put(`/users/username/${username}`, user)
  },
  deleteUser(username) {
    return apiClient.delete(`/users/username/${username}`)
  },
  checkSession() {
    return apiClient.get('/users/session')
  },

  // Review API
  getReviews() {
    return apiClient.get('/reviews')
  },
  getReview(id) {
    return apiClient.get(`/reviews/${id}`)
  },
  getReviewsByVideoId(videoId) {
    return apiClient.get(`/reviews/video/${videoId}`)
  },
  createReview(review) {
    return apiClient.post('/reviews', review)
  },
  updateReview(id, review) {
    return apiClient.put(`/reviews/${id}`, review)
  },
  deleteReview(id) {
    return apiClient.delete(`/reviews/${id}`)
  },

  // Place API
  getPlaces() {
    return apiClient.get('/places')
  },
  getPlace(id) {
    return apiClient.get(`/places/${id}`)
  },
  getPlacesByCategory(category) {
    return apiClient.get(`/places/category/${category}`)
  },
  createPlace(place) {
    return apiClient.post('/places', place)
  },
  updatePlace(id, place) {
    return apiClient.put(`/places/${id}`, place)
  },
  deletePlace(id) {
    return apiClient.delete(`/places/${id}`)
  },
  searchPlaces(keyword) {
    return apiClient.get('/places/search', { params: { keyword } })
  },
  searchPlacesFromNaver(query, page = 1) {
    return apiClient.get('/places/naver/search', { params: { query, page } })
  },

  // ChatBot API
  sendChatMessage(chatRequest) {
    return apiClient.post('/chatbot/chat', chatRequest)
  },
  checkChatBotHealth() {
    return apiClient.get('/chatbot/health')
  },

  // Community API
  getPosts() {
    return apiClient.get('/posts')
  },
  getPost(id) {
    return apiClient.get(`/posts/${id}`)
  },
  createPost(post) {
    return apiClient.post('/posts', post)
  },
  updatePost(id, post) {
    return apiClient.put(`/posts/${id}`, post)
  },
  deletePost(id) {
    return apiClient.delete(`/posts/${id}`)
  },

  // Comment API (Community)
  getCommentsByPostId(postId) {
    return apiClient.get(`/comments/post/${postId}`)
  },
  createComment(comment) {
    return apiClient.post('/comments', comment)
  },
  updateComment(id, comment) {
    return apiClient.put(`/comments/${id}`, comment)
  },
  deleteComment(id) {
    return apiClient.delete(`/comments/${id}`)
  }
}
