<template>
  <div class="chatbot-container">
    <!-- 챗봇 아이콘 버튼 -->
    <transition name="bounce">
      <button 
        v-if="!isOpen" 
        class="chatbot-icon" 
        @click="toggleChat"
        title="AI 운동 비서">
        <span class="icon">🤖</span>
        <span class="pulse-ring"></span>
      </button>
    </transition>

    <!-- 챗봇 채팅 창 -->
    <transition name="slide-up">
      <div v-if="isOpen" class="chatbot-window">
        <!-- 헤더 -->
        <div class="chatbot-header">
          <div class="header-content">
            <span class="bot-icon">🤖</span>
            <div class="header-text">
              <h3>AI 운동 비서</h3>
              <p class="status">{{ isTyping ? '입력 중...' : '온라인' }}</p>
            </div>
          </div>
          <button class="close-btn" @click="toggleChat">✕</button>
        </div>

        <!-- 메시지 영역 -->
        <div class="chatbot-messages" ref="messagesContainer">
          <div v-if="messages.length === 0" class="welcome-message">
            <p>👋 안녕하세요! SSAFIT AI 운동 비서입니다.</p>
            <p class="sub-text">운동 추천, 장소 검색, 스케줄 관리 등을 도와드립니다.</p>
            <div class="quick-actions">
              <button @click="sendQuickMessage('운동 추천해줘')">💪 운동 추천</button>
              <button @click="sendQuickMessage('우리집 근처 헬스장 찾아줘')">🗺️ 장소 검색</button>
              <button @click="sendQuickMessage('오늘 운동 계획 알려줘')">📅 스케줄 확인</button>
            </div>
          </div>

          <div 
            v-for="(message, index) in messages" 
            :key="index" 
            :class="['message', message.type]">
            <div class="message-content">
              <span v-if="message.type === 'bot'" class="message-icon">🤖</span>
              <div class="message-text" v-html="parseMarkdown(message.text)"></div>
              <span v-if="message.type === 'user'" class="message-icon">👤</span>
            </div>
            <div v-if="message.action" class="message-action">
              <button @click="executeAction(message.action, message.actionData)" class="action-btn">
                {{ getActionButtonText(message.action) }}
              </button>
              <button v-if="message.action === 'VIDEO_RECOMMEND'" @click="executeAction('ADD_VIDEO', message.actionData)" class="action-btn secondary">
                ➕ 영상 추가
              </button>
            </div>
          </div>

          <div v-if="isTyping" class="message bot">
            <div class="message-content">
              <span class="message-icon">🤖</span>
              <div class="typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>
        </div>

        <!-- 입력 영역 -->
        <div class="chatbot-input">
          <input 
            v-model="userInput" 
            @keyup.enter="sendMessage"
            placeholder="메시지를 입력하세요..."
            :disabled="isTyping"
          />
          <button @click="sendMessage" :disabled="!userInput.trim() || isTyping">
            <span>📤</span>
          </button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, nextTick, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import api from '@/services/api'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const isOpen = ref(false)
const userInput = ref('')
const messages = ref([])
const isTyping = ref(false)
const messagesContainer = ref(null)

const toggleChat = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    nextTick(() => {
      scrollToBottom()
    })
  }
}

const sendQuickMessage = (message) => {
  userInput.value = message
  sendMessage()
}

const sendMessage = async () => {
  if (!userInput.value.trim() || isTyping.value) return

  const message = userInput.value.trim()
  userInput.value = ''

  // 사용자 메시지 추가
  messages.value.push({
    type: 'user',
    text: message
  })

  scrollToBottom()
  isTyping.value = true

  try {
    // 현재 페이지 컨텍스트
    const context = route.name || 'home'
    
    // API 호출 (userId를 문자열로 변환하여 전달)
    const response = await api.sendChatMessage({
      message: message,
      userId: authStore.userId ? String(authStore.userId) : null,
      context: context
    })

    // 봇 응답 추가
    const botMessage = {
      type: 'bot',
      text: response.data.response
    }

    if (response.data.action) {
      botMessage.action = response.data.action
      botMessage.actionData = response.data.actionData
    }

    messages.value.push(botMessage)
    scrollToBottom()

  } catch (error) {
    console.error('ChatBot Error:', error)
    messages.value.push({
      type: 'bot',
      text: '죄송합니다. 오류가 발생했습니다. 다시 시도해주세요.'
    })
  } finally {
    isTyping.value = false
    scrollToBottom()
  }
}

const executeAction = (action, actionData) => {
  switch (action) {
    case 'SEARCH_PLACE':
      router.push({
        name: 'Map',
        query: { category: actionData.category }
      })
      toggleChat()
      break

    case 'ADD_SCHEDULE':
      router.push({
        name: 'Schedule',
        query: {
          exercise: actionData.exercise,
          duration: actionData.duration,
          date: actionData.date
        }
      })
      toggleChat()
      break

    case 'SCHEDULE_ADDED':
      // 이미 스케줄이 추가되었으므로 스케줄 페이지로 이동
      router.push({
        name: 'Schedule',
        query: { 
          date: actionData.date,
          refresh: Date.now() // 강제 리프레시를 위한 타임스탬프
        }
      })
      toggleChat()
      break

    case 'SCHEDULE_DELETED':
      // 스케줄이 삭제되었으므로 스케줄 페이지로 이동
      router.push({
        name: 'Schedule',
        query: { 
          date: actionData.date,
          refresh: Date.now() // 강제 리프레시를 위한 타임스탬프
        }
      })
      toggleChat()
      break

    case 'NAVIGATE_MAP':
      router.push({
        name: 'Map',
        query: {
          region: actionData.region,
          sport: actionData.sport,
          useCurrentLocation: actionData.useCurrentLocation
        }
      })
      toggleChat()
      break

    case 'VIDEO_RECOMMEND':
      // 영상 목록 페이지로 이동
      if (actionData && actionData.videos && actionData.videos.length > 0) {
        const video = actionData.videos[0]
        const videoId = video.videoId || video.youtubeId
        if (videoId) {
          window.open(`https://www.youtube.com/watch?v=${videoId}`, '_blank')
        }
      }
      break

    case 'ADD_VIDEO':
      // 로그인 체크
      if (!authStore.isLoggedIn) {
        if (confirm('로그인이 필요합니다. 로그인 페이지로 이동하시겠습니까?')) {
          // 영상 정보를 sessionStorage에 저장
          if (actionData && actionData.videos && actionData.videos.length > 0) {
            const video = actionData.videos[0]
            sessionStorage.setItem('pendingVideoAdd', JSON.stringify({
              videoId: video.videoId || video.youtubeId,
              title: video.title,
              channelTitle: video.channelTitle
            }))
          }
          router.push({ name: 'Auth', query: { redirect: '/videos' } })
          toggleChat()
        }
      } else {
        // 로그인된 경우 영상 정보와 함께 이동
        const videoData = actionData && actionData.videos && actionData.videos.length > 0 
          ? actionData.videos[0] 
          : null
        router.push({ 
          name: 'VideoList',
          query: videoData ? {
            videoId: videoData.videoId || videoData.youtubeId,
            title: videoData.title,
            channelTitle: videoData.channelTitle
          } : {}
        })
        toggleChat()
      }
      break

    case 'LOGIN_REQUIRED':
      // 로그인 페이지로 이동
      router.push({ name: 'Auth' })
      toggleChat()
      break

    case 'NAVIGATE':
      router.push(actionData.path)
      toggleChat()
      break

    default:
      console.log('Unknown action:', action)
  }
}

const getActionButtonText = (action) => {
  switch (action) {
    case 'SEARCH_PLACE':
      return '🗺️ 지도에서 보기'
    case 'ADD_SCHEDULE':
      return '📅 스케줄에 추가하기'
    case 'SCHEDULE_ADDED':
      return '👍 스케줄 확인하기'
    case 'SCHEDULE_DELETED':
      return '👍 스케줄 확인하기'
    case 'LOGIN_REQUIRED':
      return '🔐 로그인'
    case 'NAVIGATE_MAP':
      return '🗺️ 지도에서 확인'
    case 'VIDEO_RECOMMEND':
      return '🎬 영상 보기'
    case 'ADD_VIDEO':
      return '➕ 영상 추가'
    case 'NAVIGATE':
      return '➡️ 페이지 이동'
    default:
      return '실행하기'
  }
}

const parseMarkdown = (text) => {
  if (!text) return ''
  // 마크다운 링크 변환: [텍스트](URL) -> <a href="URL" target="_blank">텍스트</a>
  return text
    .replace(/\[([^\]]+)\]\(([^)]+)\)/g, '<a href="$2" target="_blank" rel="noopener noreferrer">$1</a>')
    .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
    .replace(/\n/g, '<br>')
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

// 메시지 변경 시 자동 스크롤
watch(() => messages.value.length, () => {
  scrollToBottom()
})
</script>

<style scoped>
.chatbot-container {
  position: fixed;
  bottom: 30px;
  right: 30px;
  z-index: 1000;
}

.chatbot-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  transition: all 0.3s ease;
  position: relative;
}

.chatbot-icon:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.6);
}

.chatbot-icon .icon {
  font-size: 30px;
}

.pulse-ring {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 3px solid #667eea;
  animation: pulse 2s infinite;
  opacity: 0;
}

@keyframes pulse {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  100% {
    transform: scale(1.5);
    opacity: 0;
  }
}

.chatbot-window {
  width: 380px;
  height: 600px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chatbot-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bot-icon {
  font-size: 32px;
}

.header-text h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.header-text .status {
  margin: 0;
  font-size: 12px;
  opacity: 0.9;
}

.close-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  cursor: pointer;
  font-size: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.2s;
}

.close-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.chatbot-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f8f9fa;
}

.welcome-message {
  text-align: center;
  padding: 20px;
}

.welcome-message p {
  margin: 10px 0;
  color: #495057;
}

.welcome-message .sub-text {
  font-size: 14px;
  color: #6c757d;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 20px;
}

.quick-actions button {
  background: white;
  border: 2px solid #667eea;
  color: #667eea;
  padding: 12px;
  border-radius: 10px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.2s;
}

.quick-actions button:hover {
  background: #667eea;
  color: white;
}

.message {
  margin-bottom: 15px;
  animation: fadeIn 0.3s;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-content {
  display: flex;
  align-items: flex-end;
  gap: 8px;
}

.message.user .message-content {
  flex-direction: row-reverse;
}

.message-icon {
  font-size: 24px;
  flex-shrink: 0;
}

.message-text {
  background: white;
  padding: 12px 16px;
  border-radius: 18px;
  max-width: 70%;
  word-wrap: break-word;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  line-height: 1.5;
}

.message-text a {
  color: #667eea;
  text-decoration: none;
  font-weight: 500;
  border-bottom: 1px solid #667eea;
  transition: all 0.2s;
}

.message-text a:hover {
  color: #5568d3;
  border-bottom-color: #5568d3;
}

.message.user .message-text {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.message-action {
  margin-top: 8px;
  margin-left: 32px;
}

.action-btn {
  background: #667eea;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 20px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.2s;
  margin-right: 8px;
}

.action-btn:hover {
  background: #5568d3;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(102, 126, 234, 0.3);
}

.action-btn.secondary {
  background: #48bb78;
}

.action-btn.secondary:hover {
  background: #38a169;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
  background: white;
  border-radius: 18px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #667eea;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-10px);
  }
}

.chatbot-input {
  display: flex;
  padding: 15px;
  background: white;
  border-top: 1px solid #e9ecef;
}

.chatbot-input input {
  flex: 1;
  border: 2px solid #e9ecef;
  border-radius: 25px;
  padding: 12px 20px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s;
}

.chatbot-input input:focus {
  border-color: #667eea;
}

.chatbot-input button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
  width: 45px;
  height: 45px;
  border-radius: 50%;
  margin-left: 10px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.chatbot-input button:not(:disabled):hover {
  transform: scale(1.1);
}

.chatbot-input button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.chatbot-input button span {
  font-size: 20px;
}

/* 애니메이션 */
.bounce-enter-active {
  animation: bounce-in 0.5s;
}

.bounce-leave-active {
  animation: bounce-out 0.3s;
}

@keyframes bounce-in {
  0% {
    transform: scale(0);
  }
  50% {
    transform: scale(1.2);
  }
  100% {
    transform: scale(1);
  }
}

@keyframes bounce-out {
  0% {
    transform: scale(1);
  }
  100% {
    transform: scale(0);
  }
}

.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.slide-up-leave-to {
  opacity: 0;
  transform: translateY(20px);
}

/* 스크롤바 스타일 */
.chatbot-messages::-webkit-scrollbar {
  width: 6px;
}

.chatbot-messages::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.chatbot-messages::-webkit-scrollbar-thumb {
  background: #667eea;
  border-radius: 3px;
}

.chatbot-messages::-webkit-scrollbar-thumb:hover {
  background: #5568d3;
}
</style>
