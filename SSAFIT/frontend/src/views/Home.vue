<template>
  <div class="home-page">
    <!-- Hero Section -->
    <section class="hero-section text-center position-relative">
      <div class="hero-bg-blur"></div>
      <div class="container position-relative z-1">
        <span class="badge rounded-pill bg-white text-primary mb-4 shadow-sm px-4 py-2 fw-bold">Smart Fitness Partner</span>
        <h1 class="display-3 fw-bolder mb-4 lh-sm">
          건강한 변화의 시작<br>
          <span class="text-gradient">SSAFIT</span>과 함께하세요
        </h1>
        <p class="lead text-sub mb-5 mx-auto" style="max-width: 600px;">
          검증된 유튜브 운동 영상부터 AI 기반 맞춤 코칭까지.<br>
          당신만을 위한 스마트한 운동 솔루션을 경험해보세요.
        </p>
        <div class="d-flex justify-content-center gap-3">
          <button class="btn btn-primary btn-lg px-5 py-3" @click="goToVideoSearch">운동 시작하기</button>
          <button class="btn btn-light btn-lg px-5 py-3 shadow-sm text-primary fw-bold" @click="goToMap">내 주변 헬스장</button>
        </div>
      </div>
    </section>
    
    <!-- Main Features Grid -->
    <section class="features-section container px-4">
      <div class="section-header text-center mb-5">
        <h2 class="fw-bold">주요 기능</h2>
        <p class="text-sub">SSAFIT가 제공하는 다양한 서비스를 이용해보세요</p>
      </div>

      <div class="row g-4">
        <!-- Video -->
        <div class="col-md-4 col-sm-6">
          <div class="feature-card h-100 p-4" @click="goToVideoSearch">
            <div class="icon-box bg-primary-light mb-4">
              <span class="fs-1">🎥</span>
            </div>
            <h4 class="mb-3">운동 영상</h4>
            <p class="text-sub mb-4">부위별, 난이도별 엄선된 유튜브 운동 영상을 큐레이션해드립니다.</p>
            <span class="link-arrow">바로가기 &rarr;</span>
          </div>
        </div>

        <!-- Reviews -->
        <div class="col-md-4 col-sm-6">
          <div class="feature-card h-100 p-4" @click="goToReviews">
            <div class="icon-box bg-success-light mb-4">
              <span class="fs-1">✍️</span>
            </div>
            <h4 class="mb-3">생생 리뷰</h4>
            <p class="text-sub mb-4">실제 유저들의 운동 후기와 꿀팁을 확인하고 공유해보세요.</p>
            <span class="link-arrow">바로가기 &rarr;</span>
          </div>
        </div>

        <!-- User Management -->
        <div class="col-md-4 col-sm-6">
          <div class="feature-card h-100 p-4" @click="goToUserManagement">
            <div class="icon-box bg-warning-light mb-4">
              <span class="fs-1">👥</span>
            </div>
            <h4 class="mb-3">마이페이지</h4>
            <p class="text-sub mb-4">나의 활동 내역과 신체 정보를 한눈에 관리하세요.</p>
            <span class="link-arrow">바로가기 &rarr;</span>
          </div>
        </div>
        
        <!-- Map -->
        <div class="col-md-4 col-sm-6">
          <div class="feature-card h-100 p-4" @click="goToMap">
            <div class="icon-box bg-info-light mb-4">
              <span class="fs-1">🗺️</span>
            </div>
            <h4 class="mb-3">운동 지도</h4>
            <p class="text-sub mb-4">내 위치 기반으로 가까운 헬스장과 필라테스 스튜디오를 찾아줍니다.</p>
            <span class="link-arrow">바로가기 &rarr;</span>
          </div>
        </div>

        <!-- Schedule -->
        <div class="col-md-4 col-sm-6">
          <div class="feature-card h-100 p-4" @click="goToSchedule">
            <div class="icon-box bg-danger-light mb-4">
              <span class="fs-1">📅</span>
            </div>
            <h4 class="mb-3">스케줄러</h4>
            <p class="text-sub mb-4">체계적인 운동 루틴을 계획하고 달성률을 체크하세요.</p>
            <span class="link-arrow">바로가기 &rarr;</span>
          </div>
        </div>

        <!-- Workout Stats -->
        <div class="col-md-4 col-sm-6">
          <div class="feature-card h-100 p-4" @click="goToWorkoutStats">
            <div class="icon-box bg-purple-light mb-4">
              <span class="fs-1">📊</span>
            </div>
            <h4 class="mb-3">분석 리포트</h4>
            <p class="text-sub mb-4">주간/월간 운동 기록을 시각화된 차트로 분석해드립니다.</p>
            <span class="link-arrow">바로가기 &rarr;</span>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
export default {
  name: 'HomePage',
  methods: {
    goToVideoSearch() {
      this.$router.push('/videos')
    },
    goToReviews() {
      this.$router.push('/reviews')
    },
    goToUserManagement() {
      this.$router.push('/profile')
    },
    goToMap() {
      this.$router.push('/map')
    },
    goToSchedule() {
      this.$router.push('/schedule')
    },
    goToWorkoutStats() {
      this.$router.push('/workout-stats')
    }
  }
}
</script>

<style scoped>
.hero-section {
  padding: 80px 0 100px;
  overflow: hidden;
}

.hero-bg-blur {
  position: absolute;
  top: -20%;
  left: 50%;
  transform: translateX(-50%);
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at center, rgba(67, 24, 255, 0.08) 0%, rgba(255,255,255,0) 70%);
  z-index: 0;
  pointer-events: none;
}

.feature-card {
  background: white;
  border-radius: 20px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.02);
}

.feature-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 15px 30px rgba(67, 24, 255, 0.1);
  border-color: rgba(67, 24, 255, 0.1);
}

.icon-box {
  width: 70px;
  height: 70px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #F4F7FE; /* Fallback */
}

.bg-primary-light { background-color: #E9E3FF; color: #4318FF; }
.bg-success-light { background-color: #E6FBF2; color: #01B574; }
.bg-warning-light { background-color: #FFF7E6; color: #FF9800; }
.bg-info-light { background-color: #E0F5FF; color: #00B5FF; }
.bg-danger-light { background-color: #FFE5E5; color: #FF5B5B; }
.bg-purple-light { background-color: #F3E6FF; color: #7B1FA2; }

.link-arrow {
  font-weight: 600;
  color: var(--primary-color);
  opacity: 0;
  transform: translateX(-10px);
  transition: all 0.3s ease;
  display: inline-block;
}

.feature-card:hover .link-arrow {
  opacity: 1;
  transform: translateX(0);
}

.text-sub {
  color: #8F9BBA;
}
</style>
