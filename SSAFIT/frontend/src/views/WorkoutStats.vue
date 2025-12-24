<template>
  <div class="container mt-4">
    <h2 class="mb-4">운동 기록</h2>
    
    <div class="row">
      <!-- 좌측: 사람 모양 그림 -->
      <div class="col-md-6">
        <div class="card">
          <div class="card-header bg-primary text-white">
            <h5 class="mb-0">신체 부위별 운동 부하</h5>
          </div>
          <div class="card-body text-center">
            <!-- 기간 선택 버튼 -->
            <div class="btn-group mb-4" role="group">
              <button 
                type="button" 
                class="btn btn-outline-primary"
                :class="{ active: selectedPeriod === 'day' }"
                @click="changePeriod('day')">
                하루
              </button>
              <button 
                type="button" 
                class="btn btn-outline-primary"
                :class="{ active: selectedPeriod === 'week' }"
                @click="changePeriod('week')">
                한 주
              </button>
              <button 
                type="button" 
                class="btn btn-outline-primary"
                :class="{ active: selectedPeriod === 'month' }"
                @click="changePeriod('month')">
                한 달
              </button>
              <button 
                type="button" 
                class="btn btn-outline-primary"
                :class="{ active: selectedPeriod === 'year' }"
                @click="changePeriod('year')">
                일 년
              </button>
            </div>

            <!-- 선택된 기간 표시 -->
            <div class="alert alert-info mb-3">
              <strong>선택 기간:</strong> {{ getPeriodText() }}
            </div>

            <!-- 세부 부위별 보기 체크박스 -->
            <div class="form-check mb-3 text-start">
              <input 
                class="form-check-input" 
                type="checkbox" 
                id="detailViewCheck" 
                v-model="showDetailedView">
              <label class="form-check-label" for="detailViewCheck">
                세부 부위별 보기
              </label>
            </div>

            <!-- 사람 모양 SVG -->
            <svg width="300" height="500" viewBox="0 0 300 500" class="body-svg">
              <!-- 머리 (장식용) -->
              <circle 
                cx="150" 
                cy="50" 
                r="30" 
                fill="#000000"
                stroke="#666"
                stroke-width="2"
              />

              <!-- 목 -->
              <rect 
                x="140" 
                y="75" 
                width="20" 
                height="25" 
                :fill="getBodyPartColor('목')"
                :stroke="getBodyPartStroke('목')"
                stroke-width="2"
                class="body-part"
                @click="showBodyPartDetails('목')"
                @mouseenter="highlightPart('목')"
                @mouseleave="unhighlightPart()"
              />

              <!-- 어깨 -->
              <ellipse 
                cx="150" 
                cy="115" 
                rx="60" 
                ry="20" 
                :fill="getBodyPartColor('어깨')"
                :stroke="getBodyPartStroke('어깨')"
                stroke-width="2"
                class="body-part"
                @click="showBodyPartDetails('어깨')"
                @mouseenter="highlightPart('어깨')"
                @mouseleave="unhighlightPart()"
              />
              <text v-if="showDetailedView" x="150" y="120" text-anchor="middle" fill="#fff" font-size="12" pointer-events="none">어깨</text>

              <!-- 팔 (왼쪽) -->
              <rect 
                x="90" 
                y="120" 
                width="20" 
                height="100" 
                :fill="getBodyPartColor('팔')"
                :stroke="getBodyPartStroke('팔')"
                stroke-width="2"
                class="body-part"
                @click="showBodyPartDetails('팔')"
                @mouseenter="highlightPart('팔')"
                @mouseleave="unhighlightPart()"
              />
              <!-- 팔 (오른쪽) -->
              <rect 
                x="190" 
                y="120" 
                width="20" 
                height="100" 
                :fill="getBodyPartColor('팔')"
                :stroke="getBodyPartStroke('팔')"
                stroke-width="2"
                class="body-part"
                @click="showBodyPartDetails('팔')"
                @mouseenter="highlightPart('팔')"
                @mouseleave="unhighlightPart()"
              />
              <text v-if="showDetailedView" x="100" y="170" text-anchor="middle" fill="#fff" font-size="12" pointer-events="none">팔</text>
              <text v-if="showDetailedView" x="200" y="170" text-anchor="middle" fill="#fff" font-size="12" pointer-events="none">팔</text>

              <!-- 가슴 -->
              <rect 
                x="120" 
                y="125" 
                width="60" 
                height="40" 
                :fill="getBodyPartColor('가슴')"
                :stroke="getBodyPartStroke('가슴')"
                stroke-width="2"
                class="body-part"
                @click="showBodyPartDetails('가슴')"
                @mouseenter="highlightPart('가슴')"
                @mouseleave="unhighlightPart()"
              />
              <text x="150" y="150" text-anchor="middle" fill="#fff" :font-size="showDetailedView ? '12' : '14'" :font-weight="showDetailedView ? 'normal' : 'bold'" pointer-events="none">{{ showDetailedView ? '가슴' : '상체' }}</text>

              <!-- 복부 -->
              <rect 
                x="125" 
                y="165" 
                width="50" 
                height="60" 
                :fill="getBodyPartColor('복부')"
                :stroke="getBodyPartStroke('복부')"
                stroke-width="2"
                class="body-part"
                @click="showBodyPartDetails('복부')"
                @mouseenter="highlightPart('복부')"
                @mouseleave="unhighlightPart()"
              />
              <text v-if="showDetailedView" x="150" y="200" text-anchor="middle" fill="#fff" font-size="12" pointer-events="none">복부</text>

              <!-- 등 -->
              <rect 
                x="125" 
                y="125" 
                width="50" 
                height="100" 
                :fill="getBodyPartColor('등')"
                :stroke="getBodyPartStroke('등')"
                stroke-width="2"
                opacity="0.3"
                class="body-part"
                @click="showBodyPartDetails('등')"
                @mouseenter="highlightPart('등')"
                @mouseleave="unhighlightPart()"
              />

              <!-- 허리 -->
              <rect 
                x="130" 
                y="225" 
                width="40" 
                height="30" 
                :fill="getBodyPartColor('허리')"
                :stroke="getBodyPartStroke('허리')"
                stroke-width="2"
                class="body-part"
                @click="showBodyPartDetails('허리')"
                @mouseenter="highlightPart('허리')"
                @mouseleave="unhighlightPart()"
              />
              <text v-if="showDetailedView" x="150" y="245" text-anchor="middle" fill="#fff" font-size="12" pointer-events="none">허리</text>

              <!-- 다리 (왼쪽) -->
              <rect 
                x="120" 
                y="255" 
                width="30" 
                height="120" 
                :fill="getBodyPartColor('다리')"
                :stroke="getBodyPartStroke('다리')"
                stroke-width="2"
                class="body-part"
                @click="showBodyPartDetails('다리')"
                @mouseenter="highlightPart('다리')"
                @mouseleave="unhighlightPart()"
              />
              <!-- 다리 (오른쪽) -->
              <rect 
                x="150" 
                y="255" 
                width="30" 
                height="120" 
                :fill="getBodyPartColor('다리')"
                :stroke="getBodyPartStroke('다리')"
                stroke-width="2"
                class="body-part"
                @click="showBodyPartDetails('다리')"
                @mouseenter="highlightPart('다리')"
                @mouseleave="unhighlightPart()"
              />
              <text v-if="showDetailedView" x="150" y="320" text-anchor="middle" fill="#fff" font-size="12" pointer-events="none">다리</text>
              <text v-if="!showDetailedView" x="150" y="320" text-anchor="middle" fill="#fff" font-size="14" font-weight="bold" pointer-events="none">하체</text>

              <!-- 발 (왼쪽) -->
              <ellipse 
                cx="135" 
                cy="390" 
                rx="20" 
                ry="10" 
                :fill="getBodyPartColor('발')"
                :stroke="getBodyPartStroke('발')"
                stroke-width="2"
                class="body-part"
                @click="showBodyPartDetails('발')"
                @mouseenter="highlightPart('발')"
                @mouseleave="unhighlightPart()"
              />
              <!-- 발 (오른쪽) -->
              <ellipse 
                cx="165" 
                cy="390" 
                rx="20" 
                ry="10" 
                :fill="getBodyPartColor('발')"
                :stroke="getBodyPartStroke('발')"
                stroke-width="2"
                class="body-part"
                @click="showBodyPartDetails('발')"
                @mouseenter="highlightPart('발')"
                @mouseleave="unhighlightPart()"
              />
            </svg>

            <!-- 색상 범례 -->
            <div class="mt-4">
              <h6>운동 부하 정도 (상대적)</h6>
              <div class="gradient-bar-container mb-2">
                <div class="gradient-bar"></div>
              </div>
              <div class="d-flex justify-content-between">
                <small>낮음 (파란색)</small>
                <small>높음 (빨간색)</small>
              </div>
            </div>
          </div>
        </div>

        <!-- 회원 신상 정보 -->
        <div class="card mt-3 user-info-card">
          <div class="card-header bg-info text-white">
            <h5 class="mb-0">회원 정보</h5>
          </div>
          <div class="card-body user-info-body">
            <div v-if="userProfile" class="user-profile-info">
              <div class="profile-item">
                <span class="profile-label">이름</span>
                <span class="profile-value">{{ userProfile.nickname || userProfile.username }}</span>
              </div>
              <div class="profile-item">
                <span class="profile-label">나이</span>
                <span class="profile-value">{{ userProfile.age ? userProfile.age + ' 세' : '-' }}</span>
              </div>
              <div class="profile-item">
                <span class="profile-label">신장</span>
                <span class="profile-value">{{ userProfile.height ? userProfile.height + ' cm' : '-' }}</span>
              </div>
              <div class="profile-item">
                <span class="profile-label">체중</span>
                <span class="profile-value">{{ userProfile.weight ? userProfile.weight + ' kg' : '-' }}</span>
              </div>
              <div class="profile-item">
                <span class="profile-label">성별</span>
                <span class="profile-value">{{ userProfile.gender || '-' }}</span>
              </div>
              <div class="profile-item">
                <span class="profile-label">BMI</span>
                <span class="profile-value">
                  <span v-if="userProfile.height && userProfile.weight" class="badge me-2" :class="getBmiBadgeClass()">{{ getBmiStatus() }}</span>
                  <span :class="getBmiClass()">{{ calculateBMI() }}</span>
                </span>
              </div>
            </div>
            <div v-else class="text-center text-muted py-3">
              회원 정보를 불러오는 중...
            </div>
          </div>
        </div>
      </div>

      <!-- 우측: 통계 정보 -->
      <div class="col-md-6">
        <div class="card mb-3">
          <div class="card-header bg-success text-white">
            <h5 class="mb-0">운동 통계</h5>
          </div>
          <div class="card-body">
            <div class="row text-center mb-3">
              <div class="col-md-4">
                <div class="stat-box">
                  <div class="stat-value">{{ totalWorkouts }}</div>
                  <div class="stat-label">총 운동 횟수</div>
                </div>
              </div>
              <div class="col-md-4">
                <div class="stat-box">
                  <div class="stat-value">{{ totalDuration }}</div>
                  <div class="stat-label">총 운동 시간 (분)</div>
                </div>
              </div>
              <div class="col-md-4">
                <div class="stat-box">
                  <div class="stat-value">{{ completedWorkouts }}</div>
                  <div class="stat-label">완료한 운동</div>
                </div>
              </div>
            </div>

            <!-- 부위별 상세 정보 -->
            <div v-if="hoveredPart" class="alert alert-warning">
              <strong>{{ hoveredPart }}</strong> 부위를 클릭하면 상세 정보를 볼 수 있습니다.
            </div>
          </div>
        </div>

        <!-- 부위별 운동 목록 -->
        <div class="card workout-table-card">
          <div class="card-header bg-info text-white">
            <h5 class="mb-0">부위별 운동 내역 (총 {{ workoutList.length }}개)</h5>
          </div>
          <div class="card-body">
            <div class="table-responsive">
              <table class="table table-sm table-hover workout-table">
                <thead class="table-light">
                  <tr>
                    <th>날짜</th>
                    <th>운동</th>
                    <th>부위</th>
                    <th>시간</th>
                    <th>상태</th>
                  </tr>
                </thead>
                <tbody class="workout-tbody">
                  <template v-if="workoutList.length === 0">
                    <!-- 데이터 없을 때: 3번째 줄에 메시지 표시 -->
                    <tr v-for="i in 2" :key="'empty-before-' + i" class="empty-row">
                      <td colspan="5">&nbsp;</td>
                    </tr>
                    <tr>
                      <td colspan="5" class="text-center text-muted">
                        선택한 기간에 운동 기록이 없습니다.
                      </td>
                    </tr>
                    <tr v-for="i in 2" :key="'empty-after-' + i" class="empty-row">
                      <td colspan="5">&nbsp;</td>
                    </tr>
                  </template>
                  <template v-else>
                    <!-- 데이터 있을 때: 기존 로직 -->
                    <tr v-for="workout in paginatedWorkoutList" :key="workout.id">
                      <td>{{ formatDate(workout.date) }}</td>
                      <td>{{ workout.exercise }}</td>
                      <td>
                        <span class="badge" :style="{ backgroundColor: getBodyPartColor(workout.bodyPart) }">
                          {{ workout.bodyPart }}
                        </span>
                      </td>
                      <td>{{ workout.duration || '-' }}분</td>
                      <td>
                        <span 
                          class="badge status-badge" 
                          :class="workout.completed ? 'bg-success' : 'bg-secondary'"
                          @click="toggleComplete(workout.id)"
                          style="cursor: pointer;"
                          :title="workout.completed ? '완료 → 예정' : '예정 → 완료'">
                          {{ workout.completed ? '완료' : '예정' }}
                        </span>
                      </td>
                    </tr>
                    <!-- 빈 행으로 5줄 고정 높이 유지 -->
                    <tr v-for="i in (5 - paginatedWorkoutList.length)" :key="'empty-' + i" class="empty-row">
                      <td colspan="5">&nbsp;</td>
                    </tr>
                  </template>
                </tbody>
              </table>
            </div>
            
            <!-- 페이지네이션 -->
            <nav class="mt-3">
              <ul class="pagination pagination-sm justify-content-center mb-0">
                <li class="page-item" :class="{ disabled: currentPage === 1 || totalPages === 0 }">
                  <a class="page-link" href="#" @click.prevent="changePage(currentPage - 1)">이전</a>
                </li>
                <li v-if="totalPages === 0" class="page-item active">
                  <a class="page-link" href="#">1</a>
                </li>
                <li v-for="page in totalPages" :key="page" class="page-item" :class="{ active: currentPage === page }">
                  <a class="page-link" href="#" @click.prevent="changePage(page)">{{ page }}</a>
                </li>
                <li class="page-item" :class="{ disabled: currentPage === totalPages || totalPages === 0 }">
                  <a class="page-link" href="#" @click.prevent="changePage(currentPage + 1)">다음</a>
                </li>
              </ul>
            </nav>
          </div>
        </div>

        <!-- 운동 통계 원형 그래프 -->
        <div class="card mt-3">
          <div class="card-header bg-warning text-dark">
            <h5 class="mb-0">운동별 통계</h5>
          </div>
          <div class="card-body">
            <!-- 기간 선택 버튼 -->
            <div class="btn-group mb-4 d-flex justify-content-center" role="group">
              <button 
                type="button" 
                class="btn btn-outline-warning"
                :class="{ active: selectedPeriod === 'day' }"
                @click="changePeriod('day')">
                하루
              </button>
              <button 
                type="button" 
                class="btn btn-outline-warning"
                :class="{ active: selectedPeriod === 'week' }"
                @click="changePeriod('week')">
                한 주
              </button>
              <button 
                type="button" 
                class="btn btn-outline-warning"
                :class="{ active: selectedPeriod === 'month' }"
                @click="changePeriod('month')">
                한 달
              </button>
              <button 
                type="button" 
                class="btn btn-outline-warning"
                :class="{ active: selectedPeriod === 'year' }"
                @click="changePeriod('year')">
                일 년
              </button>
            </div>
            
            <div class="text-center">
              <div class="chart-container">
                <canvas ref="pieChart" width="400" height="400"></canvas>
              </div>
              <div class="mt-3">
                <div class="exercise-legend">
                  <div v-if="completedWorkoutList.length === 0" class="legend-row">
                    <span class="legend-text text-muted">선택한 기간에 완료된 운동이 없습니다.</span>
                  </div>
                  <div v-for="(item, index) in exerciseStats" :key="item.name" class="legend-row">
                    <div class="legend-color-box" :style="{ backgroundColor: item.color }"></div>
                    <span class="legend-text">{{ item.name }}: {{ item.score }}점 ({{ item.percentage }}%)</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'WorkoutStats',
  data() {
    return {
      selectedPeriod: 'week', // day, week, month, year
      schedules: [],
      bodyPartStats: {}, // 부위별 운동 횟수
      hoveredPart: null,
      userId: null,
      pieChartInstance: null,
      userProfile: null,
      currentPage: 1,
      itemsPerPage: 5,
      showDetailedView: true
    };
  },
  computed: {
    workoutList() {
      return this.schedules
        .filter(s => this.isInSelectedPeriod(s.date))
        .sort((a, b) => new Date(b.date) - new Date(a.date));
    },
    paginatedWorkoutList() {
      const start = (this.currentPage - 1) * this.itemsPerPage;
      const end = start + this.itemsPerPage;
      return this.workoutList.slice(start, end);
    },
    totalPages() {
      return Math.ceil(this.workoutList.length / this.itemsPerPage);
    },
    completedWorkoutList() {
      return this.workoutList.filter(w => w.completed);
    },
    totalWorkouts() {
      return this.workoutList.length;
    },
    totalDuration() {
      return this.workoutList.reduce((sum, w) => sum + (w.duration || 30), 0);
    },
    completedWorkouts() {
      return this.workoutList.filter(w => w.completed).length;
    },
    exerciseStats() {
      const stats = {};
      
      // 운동별로 횟수와 시간 수집
      this.completedWorkoutList.forEach(workout => {
        const exercise = workout.exercise || '기타';
        if (!stats[exercise]) {
          stats[exercise] = { count: 0, totalDuration: 0 };
        }
        stats[exercise].count += 1;
        stats[exercise].totalDuration += (workout.duration || 0);
      });
      
      // 점수 계산 (횟수 * 1000 + 시간)
      const exerciseScores = Object.entries(stats).map(([name, data]) => ({
        name,
        count: data.count,
        totalDuration: data.totalDuration,
        score: data.count * 1000 + data.totalDuration
      }));
      
      const totalScore = exerciseScores.reduce((sum, item) => sum + item.score, 0);
      const colors = this.generateColors(exerciseScores.length);
      
      return exerciseScores
        .map((item, index) => ({
          ...item,
          percentage: ((item.score / totalScore) * 100).toFixed(1),
          color: colors[index]
        }))
        .sort((a, b) => b.score - a.score);
    }
  },
  async mounted() {
    await this.checkLogin();
    if (this.userId) {
      await this.loadSchedules();
      await this.loadUserProfile();
    }
  },
  watch: {
    exerciseStats: {
      handler() {
        this.$nextTick(() => {
          this.drawPieChart();
        });
      },
      deep: true
    },
    showDetailedView() {
      this.calculateBodyPartStats();
    }
  },
  methods: {
    async checkLogin() {
      try {
        const response = await axios.get('http://localhost:8080/api/users/session', { withCredentials: true });
        if (response.data.success && response.data.user && response.data.user.id) {
          this.userId = response.data.user.id;
        } else {
          alert('로그인이 필요합니다.');
          this.$router.push('/auth?redirect=/workout-stats');
        }
      } catch (error) {
        console.error('세션 확인 실패:', error);
        alert('로그인이 필요합니다.');
        this.$router.push('/auth?redirect=/workout-stats');
      }
    },
    async loadSchedules() {
      try {
        const response = await axios.get(`http://localhost:8080/api/schedules/user/${this.userId}`, { withCredentials: true });
        this.schedules = response.data;
        this.calculateBodyPartStats();
      } catch (error) {
        console.error('스케줄 로드 실패:', error);
        this.schedules = [];
      }
    },
    calculateBodyPartStats() {
      this.bodyPartStats = {};
      const filteredSchedules = this.schedules.filter(s => this.isInSelectedPeriod(s.date));
      
      // 부위별로 운동 데이터를 수집 (횟수와 시간 포함)
      const bodyPartData = {};
      
      filteredSchedules.forEach(schedule => {
        // 완료된 운동만 부하에 반영
        if (!schedule.completed) {
          return;
        }
        
        let parts = [];
        const bodyPart = schedule.bodyPart || '기타';
        
        // 상세보기 모드일 때
        if (this.showDetailedView) {
          // 전신 운동인 경우 모든 주요 부위에 카운트
          if (bodyPart === '전신') {
            parts = ['목', '어깨', '팔', '가슴', '복부', '등', '허리', '다리', '발'];
          } 
          // 상체 운동인 경우 (허리 포함)
          else if (bodyPart === '상체') {
            parts = ['목', '어깨', '팔', '가슴', '등', '복부', '허리'];
          }
          // 하체 운동인 경우 (발 포함)
          else if (bodyPart === '하체') {
            parts = ['다리', '발'];
          }
          // 개별 부위 매핑
          else if (['목', '팔', '어깨', '가슴', '복부', '허리', '등'].includes(bodyPart)) {
            parts = [bodyPart];
          }
          // 다리 운동은 발에도 적용
          else if (bodyPart === '다리') {
            parts = ['다리', '발'];
          }
          else if (bodyPart === '발') {
            parts = [bodyPart];
          }
          else {
            parts = [bodyPart];
          }
        } else {
          // 간단보기 모드일 때 - 상체/하체로만 구분
          if (bodyPart === '전신') {
            parts = ['상체', '하체'];
          } 
          // 허리까지는 상체
          else if (['목', '팔', '어깨', '가슴', '복부', '허리', '등', '상체'].includes(bodyPart)) {
            parts = ['상체'];
          }
          // 다리부터는 하체
          else if (['다리', '발', '하체'].includes(bodyPart)) {
            parts = ['하체'];
          }
          else {
            parts = [bodyPart];
          }
        }
        
        // 각 부위에 카운트와 시간 추가
        parts.forEach(part => {
          if (!bodyPartData[part]) {
            bodyPartData[part] = { count: 0, totalDuration: 0 };
          }
          bodyPartData[part].count += 1;
          bodyPartData[part].totalDuration += (schedule.duration || 0);
        });
      });
      
      // 부위별 점수 계산 (횟수 우선, 시간은 보조)
      // 점수 = 횟수 * 1000 + 시간
      const bodyPartScores = {};
      Object.keys(bodyPartData).forEach(part => {
        const data = bodyPartData[part];
        bodyPartScores[part] = data.count * 1000 + data.totalDuration;
      });
      
      // bodyPartStats에 점수 저장
      this.bodyPartStats = bodyPartScores;
    },
    changePeriod(period) {
      this.selectedPeriod = period;
      this.currentPage = 1; // 기간 변경 시 첫 페이지로 이동
      this.calculateBodyPartStats();
      this.$nextTick(() => {
        this.drawPieChart();
      });
    },
    changePage(page) {
      if (page < 1 || page > this.totalPages) return;
      this.currentPage = page;
    },
    isInSelectedPeriod(dateString) {
      if (!dateString) return false;
      
      // dateString을 LocalDate 형식으로 파싱 (YYYY-MM-DD)
      const dateParts = dateString.split('-');
      if (dateParts.length !== 3) return false;
      
      const scheduleDate = new Date(
        parseInt(dateParts[0]),
        parseInt(dateParts[1]) - 1, // 월은 0부터 시작
        parseInt(dateParts[2])
      );
      
      const now = new Date();
      const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
      
      switch (this.selectedPeriod) {
        case 'day':
          const scheduleDay = new Date(scheduleDate.getFullYear(), scheduleDate.getMonth(), scheduleDate.getDate());
          return scheduleDay.getTime() === today.getTime();
        case 'week':
          const weekAgo = new Date(today.getTime() - 7 * 24 * 60 * 60 * 1000);
          return scheduleDate >= weekAgo;
        case 'month':
          const monthAgo = new Date(today.getFullYear(), today.getMonth() - 1, today.getDate());
          return scheduleDate >= monthAgo;
        case 'year':
          const yearAgo = new Date(today.getFullYear() - 1, today.getMonth(), today.getDate());
          return scheduleDate >= yearAgo;
        default:
          return true;
      }
    },
    getPeriodText() {
      const now = new Date();
      switch (this.selectedPeriod) {
        case 'day':
          return `${now.getFullYear()}년 ${now.getMonth() + 1}월 ${now.getDate()}일`;
        case 'week':
          const weekAgo = new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000);
          return `${weekAgo.getMonth() + 1}월 ${weekAgo.getDate()}일 ~ ${now.getMonth() + 1}월 ${now.getDate()}일`;
        case 'month':
          return `최근 1개월`;
        case 'year':
          return `최근 1년`;
        default:
          return '';
      }
    },
    getBodyPartColor(part) {
      let score = 0;
      
      // 세부 부위별 보기일 때는 개별 부위 점수 사용
      if (this.showDetailedView) {
        score = this.bodyPartStats[part] || 0;
      } else {
        // 간단 보기일 때는 상체/하체로 그룹화
        if (['목', '어깨', '팔', '가슴', '복부', '등', '허리'].includes(part)) {
          score = this.bodyPartStats['상체'] || 0;
        } else if (['다리', '발'].includes(part)) {
          score = this.bodyPartStats['하체'] || 0;
        } else {
          score = this.bodyPartStats[part] || 0;
        }
      }
      
      // 부하 없음
      if (score === 0) return '#000000';
      
      // 전체 부위 중 최대 점수 찾기
      const scores = Object.values(this.bodyPartStats);
      if (scores.length === 0) return '#000000';
      
      const maxScore = Math.max(...scores);
      const minScore = Math.min(...scores.filter(s => s > 0));
      
      // 상대적 비율 계산 (0 ~ 1)
      let ratio;
      if (maxScore === minScore) {
        ratio = 1; // 모든 부위가 같은 점수면 최대값
      } else {
        ratio = (score - minScore) / (maxScore - minScore);
      }
      
      // HSL 색상 그라데이션 (파란색 240° -> 빨간색 0°)
      // ratio 0 (최소) = 파란색(240°), ratio 1 (최대) = 빨간색(0°)
      const hue = 240 - (ratio * 240); // 240 -> 0
      const saturation = 100; // 채도 100%
      const lightness = 50; // 명도 50%
      
      return `hsl(${hue}, ${saturation}%, ${lightness}%)`;
    },
    getBodyPartStroke(part) {
      return this.hoveredPart === part ? '#333' : '#666';
    },
    highlightPart(part) {
      this.hoveredPart = part;
    },
    unhighlightPart() {
      this.hoveredPart = null;
    },
    showBodyPartDetails(part) {
      const count = this.bodyPartStats[part] || 0;
      const workouts = this.workoutList.filter(w => w.bodyPart === part);
      
      let message = `${part} 부위 운동 정보\n\n`;
      message += `총 운동 횟수: ${count}회\n\n`;
      
      if (workouts.length > 0) {
        message += '운동 목록:\n';
        workouts.forEach((w, index) => {
          message += `${index + 1}. ${w.exercise} (${this.formatDate(w.date)})\n`;
        });
      } else {
        message += '해당 부위 운동 기록이 없습니다.';
      }
      
      alert(message);
    },
    formatDate(dateString) {
      if (!dateString) return '-';
      // LocalDate 형식 (YYYY-MM-DD)을 직접 파싱하여 시간대 문제 방지
      const parts = dateString.split('-');
      if (parts.length !== 3) return dateString;
      
      const month = parseInt(parts[1]);
      const day = parseInt(parts[2]);
      
      return `${month}/${day}`;
    },
    async toggleComplete(scheduleId) {
      try {
        await axios.put(`http://localhost:8080/api/schedules/${scheduleId}/complete`, {}, { withCredentials: true });
        // 상태 업데이트를 위해 스케줄 다시 로드
        await this.loadSchedules();
      } catch (error) {
        console.error('완료 상태 변경 실패:', error);
        alert('완료 상태 변경에 실패했습니다.');
      }
    },
    async loadUserProfile() {
      try {
        const response = await axios.get(`http://localhost:8080/api/users/${this.userId}`, { withCredentials: true });
        this.userProfile = response.data;
      } catch (error) {
        console.error('회원 정보 로드 실패:', error);
        this.userProfile = null;
      }
    },
    calculateBMI() {
      if (!this.userProfile || !this.userProfile.height || !this.userProfile.weight) {
        return '-';
      }
      const heightM = this.userProfile.height / 100;
      const bmi = (this.userProfile.weight / (heightM * heightM)).toFixed(1);
      return bmi;
    },
    getBmiClass() {
      const bmi = parseFloat(this.calculateBMI());
      if (isNaN(bmi)) return '';
      
      if (bmi < 18.5) return 'text-info'; // 저체중
      if (bmi < 23) return 'text-success'; // 정상
      if (bmi < 25) return 'text-warning'; // 과체중
      return 'text-danger'; // 비만
    },
    getBmiBadgeClass() {
      const bmi = parseFloat(this.calculateBMI());
      if (isNaN(bmi)) return 'bg-secondary';
      
      if (bmi < 18.5) return 'bg-info';
      if (bmi < 23) return 'bg-success';
      if (bmi < 25) return 'bg-warning';
      return 'bg-danger';
    },
    getBmiStatus() {
      const bmi = parseFloat(this.calculateBMI());
      if (isNaN(bmi)) return '-';
      
      if (bmi < 18.5) return '저체중';
      if (bmi < 23) return '정상';
      if (bmi < 25) return '과체중';
      return '비만';
    },
    generateColors(count) {
      const colors = [];
      for (let i = 0; i < count; i++) {
        const hue = (i * 360) / count;
        colors.push(`hsl(${hue}, 70%, 60%)`);
      }
      return colors;
    },
    drawPieChart() {
      if (!this.$refs.pieChart) return;
      
      const canvas = this.$refs.pieChart;
      const ctx = canvas.getContext('2d');
      
      // 캔버스 초기화
      ctx.clearRect(0, 0, canvas.width, canvas.height);
      
      const centerX = canvas.width / 2;
      const centerY = canvas.height / 2;
      const radius = Math.min(centerX, centerY) - 20;
      
      // 데이터가 없을 때 빈 원형 그래프 그리기
      if (this.exerciseStats.length === 0) {
        ctx.beginPath();
        ctx.arc(centerX, centerY, radius, 0, 2 * Math.PI);
        ctx.fillStyle = '#e9ecef';
        ctx.fill();
        ctx.strokeStyle = '#dee2e6';
        ctx.lineWidth = 2;
        ctx.stroke();
        return;
      }
      
      let currentAngle = -Math.PI / 2; // 12시 방향부터 시작
      const totalScore = this.exerciseStats.reduce((sum, stat) => sum + stat.score, 0);
      
      this.exerciseStats.forEach((stat) => {
        const sliceAngle = (stat.score / totalScore) * 2 * Math.PI;
        
        // 파이 조각 그리기
        ctx.beginPath();
        ctx.moveTo(centerX, centerY);
        ctx.arc(centerX, centerY, radius, currentAngle, currentAngle + sliceAngle);
        ctx.closePath();
        ctx.fillStyle = stat.color;
        ctx.fill();
        
        // 테두리
        ctx.strokeStyle = '#fff';
        ctx.lineWidth = 2;
        ctx.stroke();
        
        // 텍스트 위치 계산 (파이 조각 중앙)
        const textAngle = currentAngle + sliceAngle / 2;
        const textRadius = radius * 0.7; // 반지름의 70% 위치
        const textX = centerX + Math.cos(textAngle) * textRadius;
        const textY = centerY + Math.sin(textAngle) * textRadius;
        
        // 운동명 표시 (비율이 5% 이상일 때만)
        if (stat.percentage >= 5) {
          ctx.fillStyle = '#000';
          ctx.font = 'bold 14px Arial';
          ctx.textAlign = 'center';
          ctx.textBaseline = 'middle';
          
          // 텍스트 배경 (가독성 향상)
          const textWidth = ctx.measureText(stat.name).width;
          ctx.fillStyle = 'rgba(255, 255, 255, 0.8)';
          ctx.fillRect(textX - textWidth / 2 - 4, textY - 10, textWidth + 8, 20);
          
          // 운동명 텍스트
          ctx.fillStyle = '#000';
          ctx.fillText(stat.name, textX, textY);
        }
        
        currentAngle += sliceAngle;
      });
    }
  }
};
</script>

<style scoped>
.body-svg {
  max-width: 100%;
  height: auto;
}

.body-part {
  cursor: pointer;
  transition: all 0.3s ease;
}

.body-part:hover {
  opacity: 0.8;
  stroke-width: 3;
}

.legend-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 5px;
}

.legend-color {
  width: 40px;
  height: 20px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

.gradient-bar-container {
  width: 100%;
  padding: 0 10px;
}

.gradient-bar {
  height: 30px;
  background: linear-gradient(to right, 
    hsl(240, 100%, 50%), 
    hsl(180, 100%, 50%), 
    hsl(120, 100%, 50%), 
    hsl(60, 100%, 50%), 
    hsl(0, 100%, 50%)
  );
  border-radius: 8px;
  border: 2px solid #ccc;
}

.stat-box {
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 2rem;
  font-weight: bold;
  color: #28a745;
}

.stat-label {
  font-size: 0.85rem;
  color: #6c757d;
  margin-top: 5px;
}

.gap-3 {
  gap: 1rem;
}

.sticky-top {
  position: sticky;
  top: 0;
  background-color: #f8f9fa;
  z-index: 10;
}

.status-badge {
  transition: all 0.2s;
  user-select: none;
}

.status-badge:hover {
  opacity: 0.8;
  transform: scale(1.05);
}

.status-badge:active {
  transform: scale(0.95);
}

.chart-container {
  width: 400px;
  height: 400px;
  margin: 0 auto;
  position: relative;
}

.exercise-legend {
  height: 250px;
  overflow-y: auto;
  text-align: left;
  padding: 10px;
}

.legend-row {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  padding: 5px;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.legend-row:hover {
  background-color: #f8f9fa;
}

.legend-color-box {
  width: 20px;
  height: 20px;
  border-radius: 3px;
  margin-right: 10px;
  border: 1px solid #ddd;
  flex-shrink: 0;
}

.legend-text {
  font-size: 0.9rem;
  color: #333;
}

.user-info-card {
  height: fit-content;
}

.user-info-body {
  padding: 1rem;
  padding-bottom: calc(1rem + 26px);
}

.user-profile-info {
  padding: 0;
}

.profile-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  margin-bottom: 6px;
  background-color: #f8f9fa;
  border-radius: 5px;
  transition: background-color 0.2s;
}

.profile-item:last-child {
  margin-bottom: 0;
}

.profile-item:hover {
  background-color: #e9ecef;
}

.profile-label {
  font-weight: 600;
  color: #495057;
  font-size: 0.85rem;
}

.profile-value {
  font-size: 0.95rem;
  color: #212529;
  font-weight: 500;
}

/* 부위별 운동 내역 테이블 고정 크기 */
.workout-table-card {
  min-height: 400px;
}

.workout-table {
  table-layout: fixed;
  margin-bottom: 0;
}

.workout-tbody tr {
  height: 45px;
}

.workout-tbody tr td {
  vertical-align: middle;
}

.workout-tbody .empty-row {
  height: 45px;
  pointer-events: none;
}

.workout-tbody .empty-row td {
  border-top: none !important;
  border-bottom: 1px solid #dee2e6 !important;
}
</style>
