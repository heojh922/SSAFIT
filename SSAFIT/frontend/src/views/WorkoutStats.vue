<template>
  <div class="stats-page-container container py-5">
    <!-- Header Section -->
    <div class="d-flex flex-column flex-md-row justify-content-between align-items-center align-items-md-end mb-5">
      <div class="text-center text-md-start mb-3 mb-md-0">
        <span class="badge rounded-pill bg-white text-primary mb-3 shadow-sm px-3 py-2 fw-bold">Workout Analysis</span>
        <h1 class="display-5 fw-bold mb-3">나의 운동 분석</h1>
        <p class="text-sub lead mb-0">데이터로 보는 나의 성장 기록</p>
      </div>
      <button class="btn btn-primary btn-lg rounded-pill px-4 shadow-sm" @click="generateReport">
        <i class="bi bi-stars me-2"></i>종합 분석 리포트
      </button>
    </div>
    
    <div class="row g-4">
      <!-- 좌측: 신체 부위별 부하 & 회원 정보 -->
      <div class="col-lg-6">
        <!-- 신체 부위별 운동 부하 카드 -->
        <div class="card border-0 shadow-sm rounded-4 mb-4 overflow-hidden">
          <div class="card-body p-4">
            <div class="d-flex justify-content-between align-items-center mb-4">
              <h4 class="fw-bold mb-0">신체 부위별 운동 부하</h4>
            </div>

            <!-- 기간 선택 버튼 -->
            <div class="d-flex justify-content-center mb-4">
              <div class="btn-group shadow-sm rounded-pill" role="group">
                <button 
                  type="button" 
                  class="btn btn-light rounded-pill px-3"
                  :class="{ 'active-period': selectedPeriod === 'day' }"
                  @click="changePeriod('day')">
                  1일
                </button>
                <button 
                  type="button" 
                  class="btn btn-light rounded-pill px-3"
                  :class="{ 'active-period': selectedPeriod === 'week' }"
                  @click="changePeriod('week')">
                  1주
                </button>
                <button 
                  type="button" 
                  class="btn btn-light rounded-pill px-3"
                  :class="{ 'active-period': selectedPeriod === 'month' }"
                  @click="changePeriod('month')">
                  1개월
                </button>
                <button 
                  type="button" 
                  class="btn btn-light rounded-pill px-3"
                  :class="{ 'active-period': selectedPeriod === 'year' }"
                  @click="changePeriod('year')">
                  1년
                </button>
              </div>
            </div>

            <!-- 선택된 기간 표시 -->
            <div class="text-center mb-4">
              <span class="badge bg-light text-dark border px-3 py-2 rounded-pill">
                <i class="bi bi-calendar-check me-1"></i> {{ getPeriodText() }}
              </span>
            </div>

            <!-- 사람 모양 SVG (히트맵 스타일) -->
            <div class="text-center position-relative mb-4">
              <svg width="300" height="500" viewBox="0 0 300 500" class="body-svg">
                <defs>
                  <!-- 히트맵용 방사형 그라데이션 (빨강 -> 투명) -->
                  <radialGradient id="heatGradient" cx="50%" cy="50%" r="50%" fx="50%" fy="50%">
                    <stop offset="0%" stop-color="#ff4444" stop-opacity="1" />
                    <stop offset="100%" stop-color="#ff4444" stop-opacity="0" />
                  </radialGradient>
                  
                  <!-- 신체 클립 패스 (단순화된 실루엣) -->
                  <clipPath id="bodyClip">
                    <!-- Head -->
                    <path d="M150 30 C130 30 115 45 115 65 C115 85 130 100 150 100 C170 100 185 85 185 65 C185 45 170 30 150 30 Z" />
                    <!-- Torso (Neck + Shoulders + Chest + Abs + Back + Waist) -->
                    <path d="M138 95 L115 110 Q100 110 90 130 L105 150 L120 250 L180 250 L195 150 L210 130 Q200 110 185 110 L162 95 Q150 105 138 95 Z" />
                    <!-- Arms -->
                    <path d="M90 130 L70 190 L85 260 L105 250 L100 190 L105 150 Z" />
                    <path d="M210 130 L230 190 L215 260 L195 250 L200 190 L195 150 Z" />
                    <!-- Legs (Thighs + Calves + Feet) -->
                    <path d="M120 250 L115 360 L120 460 L115 480 L145 480 L140 460 L145 360 L150 250 Z" />
                    <path d="M180 250 L185 360 L180 460 L185 480 L155 480 L160 460 L155 360 L150 250 Z" />
                  </clipPath>
                </defs>

                <!-- 베이스 바디 (회색 실루엣) -->
                <g fill="#e9ecef" stroke="none">
                   <!-- Head -->
                   <path d="M150 30 C130 30 115 45 115 65 C115 85 130 100 150 100 C170 100 185 85 185 65 C185 45 170 30 150 30 Z" />
                   <!-- Torso -->
                   <path d="M138 95 L115 110 Q100 110 90 130 L105 150 L120 250 L180 250 L195 150 L210 130 Q200 110 185 110 L162 95 Q150 105 138 95 Z" />
                   <!-- Arms -->
                   <path d="M90 130 L70 190 L85 260 L105 250 L100 190 L105 150 Z" />
                   <path d="M210 130 L230 190 L215 260 L195 250 L200 190 L195 150 Z" />
                   <!-- Legs -->
                   <path d="M120 250 L115 360 L120 460 L115 480 L145 480 L140 460 L145 360 L150 250 Z" />
                   <path d="M180 250 L185 360 L180 460 L185 480 L155 480 L160 460 L155 360 L150 250 Z" />
                </g>

                <!-- 히트맵 오버레이 (클리핑 적용) -->
                <g clip-path="url(#bodyClip)">
                  <circle v-for="point in heatPoints" :key="point.id" 
                          :cx="point.x" :cy="point.y" :r="point.r" 
                          fill="url(#heatGradient)" 
                          :opacity="getHeatOpacity(point.part)" />
                </g>
              </svg>
            </div>

            <!-- 색상 범례 -->
            <div class="bg-light rounded-3 p-3">
              <h6 class="small text-muted mb-2">운동 부하 집중도</h6>
              <div class="d-flex align-items-center gap-2">
                <span class="small text-muted">Low</span>
                <div class="flex-grow-1 rounded-pill" style="height: 8px; background: linear-gradient(to right, #e9ecef, #ff4444);"></div>
                <span class="small text-muted">High</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 회원 신상 정보 카드 -->
        <div class="card border-0 shadow-sm rounded-4 mb-4">
          <div class="card-body p-4">
            <h5 class="fw-bold mb-4">회원 정보</h5>
            <div v-if="userProfile" class="row g-3">
              <div class="col-6">
                <div class="p-3 bg-light rounded-3 h-100">
                  <div class="small text-muted mb-1">이름</div>
                  <div class="fw-bold">{{ userProfile.nickname || userProfile.username }}</div>
                </div>
              </div>
              <div class="col-6">
                <div class="p-3 bg-light rounded-3 h-100">
                  <div class="small text-muted mb-1">나이</div>
                  <div class="fw-bold">{{ userProfile.age ? userProfile.age + ' 세' : '-' }}</div>
                </div>
              </div>
              <div class="col-6">
                <div class="p-3 bg-light rounded-3 h-100">
                  <div class="small text-muted mb-1">신장 / 체중</div>
                  <div class="fw-bold">
                    {{ userProfile.height ? userProfile.height + ' cm' : '-' }} / 
                    {{ userProfile.weight ? userProfile.weight + ' kg' : '-' }}
                  </div>
                </div>
              </div>
              <div class="col-6">
                <div class="p-3 bg-light rounded-3 h-100">
                  <div class="small text-muted mb-1">BMI</div>
                  <div class="d-flex align-items-center gap-2">
                    <span class="fw-bold" :class="getBmiClass()">{{ calculateBMI() }}</span>
                    <span v-if="userProfile.height && userProfile.weight" class="badge rounded-pill" :class="getBmiBadgeClass()">{{ getBmiStatus() }}</span>
                  </div>
                </div>
              </div>
            </div>
            <div v-else class="text-center text-muted py-3">
              <div class="spinner-border spinner-border-sm text-primary" role="status"></div>
              <span class="ms-2">정보를 불러오는 중...</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 우측: 통계 정보 -->
      <div class="col-lg-6">
        <!-- 요약 통계 카드 -->
        <div class="card border-0 shadow-sm rounded-4 mb-4 bg-white text-dark overflow-hidden position-relative">
          <div class="card-body p-4 position-relative z-1">
            <h5 class="fw-bold mb-4">운동 요약</h5>
            <div class="row text-center">
              <div class="col-4 border-end">
                <div class="display-6 fw-bold mb-1">{{ totalWorkouts }}</div>
                <div class="small text-muted">총 횟수</div>
              </div>
              <div class="col-4 border-end">
                <div class="display-6 fw-bold mb-1">{{ totalDuration }}</div>
                <div class="small text-muted">총 시간(분)</div>
              </div>
              <div class="col-4">
                <div class="display-6 fw-bold mb-1">{{ completedWorkouts }}</div>
                <div class="small text-muted">완료</div>
              </div>
            </div>
          </div>
          <!-- 장식용 배경 원 -->
          <div class="position-absolute top-0 end-0 translate-middle-y bg-light opacity-50 rounded-circle" style="width: 200px; height: 200px; margin-right: -50px; margin-top: -50px;"></div>
        </div>

        <!-- 부위별 운동 목록 카드 -->
        <div class="card border-0 shadow-sm rounded-4 mb-4">
          <div class="card-body p-4">
            <div class="d-flex justify-content-between align-items-center mb-4">
              <h5 class="fw-bold mb-0">최근 운동 내역</h5>
              <span class="badge bg-light text-dark rounded-pill">Total {{ workoutList.length }}</span>
            </div>
            
            <div class="table-responsive">
              <table class="table table-hover align-middle">
                <thead class="table-light">
                  <tr>
                    <th class="border-0 rounded-start ps-3">날짜</th>
                    <th class="border-0">운동</th>
                    <th class="border-0">부위</th>
                    <th class="border-0">시간</th>
                    <th class="border-0 rounded-end pe-3 text-end">상태</th>
                  </tr>
                </thead>
                <tbody>
                  <template v-if="workoutList.length === 0">
                    <tr>
                      <td colspan="5" class="text-center py-5 text-muted">
                        <i class="bi bi-clipboard-x display-4 d-block mb-3 opacity-50"></i>
                        선택한 기간에 운동 기록이 없습니다.
                      </td>
                    </tr>
                  </template>
                  <template v-else>
                    <tr v-for="workout in paginatedWorkoutList" :key="workout.id" class="cursor-pointer workout-row" @click="openDetailModal(workout)">
                      <td class="ps-3 fw-medium text-muted">{{ formatDate(workout.date) }}</td>
                      <td class="fw-bold text-dark">{{ workout.exercise }}</td>
                      <td>
                        <span class="badge rounded-pill fw-normal" 
                              :style="{ backgroundColor: getBodyPartColor(workout.bodyPart), color: '#fff', textShadow: '0 1px 2px rgba(0,0,0,0.3)' }">
                          {{ workout.bodyPart }}
                        </span>
                      </td>
                      <td class="text-muted">{{ workout.duration || '-' }}분</td>
                      <td class="text-end pe-3">
                        <button 
                          class="btn btn-sm rounded-pill px-3" 
                          :class="workout.completed ? 'btn-soft-success' : 'btn-soft-secondary'"
                          @click.stop="toggleComplete(workout.id)"
                          :title="workout.completed ? '완료 → 예정' : '예정 → 완료'">
                          {{ workout.completed ? '완료' : '예정' }}
                        </button>
                      </td>
                    </tr>
                  </template>
                </tbody>
              </table>
            </div>
            
            <!-- 페이지네이션 -->
            <nav class="mt-4" v-if="totalPages > 0">
              <ul class="pagination justify-content-center mb-0">
                <li class="page-item" :class="{ disabled: currentPage === 1 }">
                  <a class="page-link border-0 rounded-circle mx-1 d-flex align-items-center justify-content-center" 
                     href="#" @click.prevent="changePage(currentPage - 1)" style="width: 32px; height: 32px;">
                    <i class="bi bi-chevron-left"></i>
                  </a>
                </li>
                <li v-for="page in totalPages" :key="page" class="page-item" :class="{ active: currentPage === page }">
                  <a class="page-link border-0 rounded-circle mx-1 d-flex align-items-center justify-content-center" 
                     href="#" @click.prevent="changePage(page)" style="width: 32px; height: 32px;">
                    {{ page }}
                  </a>
                </li>
                <li class="page-item" :class="{ disabled: currentPage === totalPages }">
                  <a class="page-link border-0 rounded-circle mx-1 d-flex align-items-center justify-content-center" 
                     href="#" @click.prevent="changePage(currentPage + 1)" style="width: 32px; height: 32px;">
                    <i class="bi bi-chevron-right"></i>
                  </a>
                </li>
              </ul>
            </nav>
          </div>
        </div>

        <!-- 운동 통계 원형 그래프 카드 -->
        <div class="card border-0 shadow-sm rounded-4">
          <div class="card-body p-4">
            <h5 class="fw-bold mb-4">운동별 점유율</h5>
            
            <div class="row align-items-center">
              <div class="col-md-7 text-center">
                <div class="chart-container mx-auto">
                  <canvas ref="pieChart" width="300" height="300"></canvas>
                </div>
              </div>
              <div class="col-md-5">
                <div class="exercise-legend custom-scrollbar pe-2">
                  <div v-if="completedWorkoutList.length === 0" class="text-center text-muted py-4">
                    데이터 없음
                  </div>
                  <div v-for="(item, index) in exerciseStats" :key="item.name" class="legend-row mb-2 p-2 rounded-3">
                    <div class="d-flex align-items-center justify-content-between w-100">
                      <div class="d-flex align-items-center">
                        <div class="legend-color-box shadow-sm" :style="{ backgroundColor: item.color }"></div>
                        <span class="fw-bold small text-truncate" style="max-width: 80px;">{{ item.name }}</span>
                      </div>
                      <div class="text-end">
                        <div class="fw-bold small">{{ item.percentage }}%</div>
                        <div class="text-muted x-small">{{ item.count }}회</div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 스케줄 상세/수정 모달 -->
    <div v-if="showDetailModal" class="modal-backdrop-custom">
      <div class="modal-dialog modal-dialog-centered custom-modal-width">
        <div class="modal-content border-0 shadow-lg rounded-4 bg-white">
          <div class="modal-header border-0 p-5 pb-0">
            <h5 class="modal-title fw-bold">📝 스케줄 상세</h5>
            <button type="button" class="btn-close" @click="closeDetailModal"></button>
          </div>
          <div class="modal-body p-5">
            <div class="mb-4">
              <label class="form-label fw-bold">운동 종목</label>
              <select v-model="selectedSchedule.exercise" class="form-select form-select-lg bg-light border-0">
                <option v-for="ex in allExercises" :key="ex" :value="ex">{{ ex }}</option>
              </select>
            </div>
            
            <div class="mb-4">
              <label class="form-label fw-bold">운동 부위</label>
              <select v-model="selectedSchedule.bodyPart" class="form-select form-select-lg bg-light border-0">
                <option value="전신">전신</option>
                <option value="상체">상체</option>
                <option value="하체">하체</option>
                <option value="어깨">어깨</option>
                <option value="팔">팔</option>
                <option value="가슴">가슴</option>
                <option value="복부">복부</option>
                <option value="허리">허리</option>
                <option value="등">등</option>
                <option value="다리">다리</option>
              </select>
            </div>

            <div class="mb-4">
              <label class="form-label fw-bold">운동 시간</label>
              <select v-model="selectedSchedule.duration" class="form-select form-select-lg bg-light border-0" @change="handleDurationChange">
                <option :value="null">없음</option>
                <option :value="0">0분</option>
                <option :value="10">10분</option>
                <option :value="20">20분</option>
                <option :value="30">30분</option>
                <option :value="40">40분</option>
                <option :value="50">50분</option>
                <option :value="60">60분</option>
                <option :value="70">70분</option>
                <option :value="80">80분</option>
                <option :value="90">90분</option>
                <option :value="100">100분</option>
                <option :value="110">110분</option>
                <option :value="120">120분</option>
                <option value="custom">직접입력</option>
              </select>
              <input v-if="showCustomDuration" v-model="customDurationInput" type="number" class="form-control form-control-lg mt-2 bg-light border-0" 
                     placeholder="운동 시간 (분)을 입력하세요" min="0">
            </div>

            <div class="mb-4">
              <label class="form-label fw-bold">상세 기록</label>
              <textarea v-model="selectedSchedule.detail" class="form-control bg-light border-0" rows="5" 
                        placeholder="운동 강도, 세트 수, 느낀 점 등을 자유롭게 기록하세요..."></textarea>
            </div>

            <div class="mb-4">
              <label class="form-label fw-bold">상태</label>
              <div class="d-flex gap-2">
                <button 
                  class="btn flex-grow-1 py-2" 
                  :class="selectedSchedule.completed ? 'btn-success' : 'btn-outline-secondary'"
                  @click="selectedSchedule.completed = true">
                  완료
                </button>
                <button 
                  class="btn flex-grow-1 py-2" 
                  :class="!selectedSchedule.completed ? 'btn-warning' : 'btn-outline-secondary'"
                  @click="selectedSchedule.completed = false">
                  예정
                </button>
              </div>
            </div>
          </div>
          <div class="modal-footer border-0 pt-0 px-5 pb-5 justify-content-end gap-2">
            <button type="button" class="btn btn-primary btn-lg rounded-3 px-4" @click="updateSchedule">저장</button>
            <button type="button" class="btn btn-danger btn-lg rounded-3 px-4" @click="deleteSchedule">삭제</button>
          </div>
        </div>
      </div>
    </div>

    <!-- AI 분석 리포트 모달 -->
    <div v-if="showReportModal" class="modal-backdrop-custom">
      <div class="modal-dialog modal-dialog-centered custom-modal-width modal-xl">
        <div class="modal-content border-0 shadow-lg rounded-4 bg-white">
          <div class="modal-header border-0 p-5 pb-0">
            <h5 class="modal-title fw-bold"><i class="bi bi-robot me-2"></i>AI 종합 분석 리포트</h5>
            <button type="button" class="btn-close" @click="closeReportModal"></button>
          </div>
          <div class="modal-body p-0">
            <div v-if="reportLoading" class="text-center py-5">
              <div class="spinner-border text-primary mb-3" role="status" style="width: 3rem; height: 3rem;"></div>
              <h5 class="fw-bold text-muted">AI가 데이터를 분석하고 있습니다...</h5>
              <p class="text-muted small">잠시만 기다려주세요. (약 10~20초 소요)</p>
            </div>
            
            <div v-else-if="parsedReport" class="report-container">
              <!-- 1. Header / Summary -->
              <div class="report-header bg-primary-subtle p-4 rounded-top-4">
                 <div class="row align-items-center">
                    <div class="col-md-5 text-center mb-3 mb-md-0">
                       <div class="bmi-card bg-white p-3 rounded-4 shadow-sm d-inline-block mb-3" style="min-width: 150px;">
                          <h6 class="text-muted mb-1 small">나의 BMI</h6>
                          <h2 class="fw-bold text-primary mb-0">{{ calculateBMI() }}</h2>
                          <span class="badge rounded-pill mt-2" :class="getBmiBadgeClass(calculateBMI())">{{ getBmiStatus() }}</span>
                       </div>
                       <div class="bg-white p-3 rounded-4 shadow-sm text-start">
                          <p class="small text-muted mb-0" style="line-height: 1.5;">{{ parsedReport.bmiAnalysis }}</p>
                       </div>
                    </div>
                    <div class="col-md-7 text-center position-relative">
                       <!-- Radar Chart -->
                       <div class="radar-chart-container mx-auto position-relative" style="width: 220px; height: 220px;">
                          <svg viewBox="0 0 200 200" class="w-100 h-100">
                             <!-- Background Hexagons -->
                             <polygon points="100,20 169.3,60 169.3,140 100,180 30.7,140 30.7,60" fill="#fff" stroke="#dee2e6" stroke-width="1"/>
                             <polygon points="100,40 152,70 152,130 100,160 48,130 48,70" fill="none" stroke="#e9ecef" stroke-width="1"/>
                             <polygon points="100,60 134.6,80 134.6,120 100,140 65.4,120 65.4,80" fill="none" stroke="#e9ecef" stroke-width="1"/>
                             <!-- Axes Lines -->
                             <line x1="100" y1="100" x2="100" y2="20" stroke="#e9ecef" stroke-dasharray="4"/>
                             <line x1="100" y1="100" x2="169.3" y2="60" stroke="#e9ecef" stroke-dasharray="4"/>
                             <line x1="100" y1="100" x2="169.3" y2="140" stroke="#e9ecef" stroke-dasharray="4"/>
                             <line x1="100" y1="100" x2="100" y2="180" stroke="#e9ecef" stroke-dasharray="4"/>
                             <line x1="100" y1="100" x2="30.7" y2="140" stroke="#e9ecef" stroke-dasharray="4"/>
                             <line x1="100" y1="100" x2="30.7" y2="60" stroke="#e9ecef" stroke-dasharray="4"/>
                             <!-- Data Polygon -->
                             <polygon :points="getRadarPoints()" fill="rgba(13, 110, 253, 0.6)" stroke="#0d6efd" stroke-width="2"/>
                             <!-- Labels -->
                             <text x="100" y="15" text-anchor="middle" font-size="11" font-weight="bold" fill="#495057">어깨/팔</text>
                             <text x="185" y="60" text-anchor="start" font-size="11" font-weight="bold" fill="#495057">가슴</text>
                             <text x="185" y="145" text-anchor="start" font-size="11" font-weight="bold" fill="#495057">등/허리</text>
                             <text x="100" y="195" text-anchor="middle" font-size="11" font-weight="bold" fill="#495057">복부</text>
                             <text x="15" y="145" text-anchor="end" font-size="11" font-weight="bold" fill="#495057">하체</text>
                             <text x="15" y="60" text-anchor="end" font-size="11" font-weight="bold" fill="#495057">유산소</text>
                          </svg>
                       </div>
                       <div class="mt-2 small text-primary fw-bold"><i class="bi bi-hexagon-fill me-1"></i>신체 밸런스</div>
                    </div>
                 </div>
              </div>

              <!-- 2. Recommendations -->
              <div class="p-4">
                 <h5 class="fw-bold mb-3 text-dark"><i class="bi bi-lightning-charge-fill text-warning me-2"></i>AI 추천 운동</h5>
                 <div class="row g-3">
                    <div v-for="(rec, idx) in parsedReport.recommendations" :key="idx" class="col-md-4">
                       <div class="card h-100 border-0 shadow-sm bg-light hover-lift transition-all">
                          <div class="card-body">
                             <div class="d-flex align-items-center mb-2">
                                <span class="badge bg-primary rounded-circle me-2" style="width: 24px; height: 24px; display: flex; align-items: center; justify-content: center;">{{ idx + 1 }}</span>
                                <h6 class="fw-bold text-dark mb-0 text-truncate">{{ rec.title }}</h6>
                             </div>
                             <p class="small text-muted mb-0" style="line-height: 1.4;">{{ rec.desc }}</p>
                          </div>
                       </div>
                    </div>
                 </div>
              </div>

              <!-- 3. Analysis & Advice -->
              <div class="p-4 border-top bg-white">
                 <div class="row g-4">
                    <div class="col-md-6">
                        <h6 class="fw-bold text-secondary mb-3"><i class="bi bi-graph-up-arrow me-2"></i>최근 운동 분석</h6>
                        <div class="bg-light p-3 rounded-3 h-100">
                            <p class="text-dark small mb-3" style="line-height: 1.6;">{{ parsedReport.recentAnalysis }}</p>
                            <hr class="my-2 border-secondary opacity-10">
                            <p class="text-dark small mb-0" style="line-height: 1.6;">{{ parsedReport.bodyPartBalance }}</p>
                        </div>
                    </div>
                    <div class="col-md-6">
                        <div class="advice-box bg-primary text-white p-4 rounded-4 position-relative overflow-hidden h-100 d-flex flex-column justify-content-center">
                            <i class="bi bi-quote position-absolute top-0 start-0 display-1 opacity-25 ms-3" style="transform: translateY(-20px);"></i>
                            <div class="position-relative z-1">
                                <h6 class="fw-bold mb-3 text-white-50">전문가의 조언</h6>
                                <p class="mb-3 opacity-90 small" style="line-height: 1.6;">{{ parsedReport.advice }}</p>
                                <div class="d-flex align-items-center mt-3 pt-3 border-top border-white border-opacity-25">
                                    <i class="bi bi-chat-heart-fill me-2 text-warning"></i>
                                    <span class="fw-bold fst-italic small">"{{ parsedReport.motivation }}"</span>
                                </div>
                            </div>
                        </div>
                    </div>
                 </div>
              </div>
            </div>
            
            <div v-else class="modal-body p-5">
              <div class="report-content" style="white-space: pre-wrap; line-height: 1.6; font-size: 1.05rem;">{{ reportContent }}</div>
            </div>
          </div>
          <div class="modal-footer border-0 pt-0 px-5 pb-5">
            <button type="button" class="btn btn-secondary btn-lg rounded-3 px-4" @click="closeReportModal">닫기</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import { EXERCISES } from '@/constants/exercises';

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
      showDetailedView: true,
      
      // 스케줄 상세/수정 모달 관련
      showDetailModal: false,
      selectedSchedule: null,
      showCustomDuration: false,
      customDurationInput: '',
      allExercises: EXERCISES,
      
      // 리포트 모달 관련
      showReportModal: false,
      reportLoading: false,
      reportContent: '',
      parsedReport: null,
      
      // 히트맵 포인트 정의
      heatPoints: [
        { id: 'neck', part: '목', x: 150, y: 100, r: 25 },
        { id: 'shoulder_l', part: '어깨', x: 115, y: 120, r: 35 },
        { id: 'shoulder_r', part: '어깨', x: 185, y: 120, r: 35 },
        { id: 'chest', part: '가슴', x: 150, y: 145, r: 40 },
        { id: 'arm_l', part: '팔', x: 85, y: 180, r: 30 },
        { id: 'arm_r', part: '팔', x: 215, y: 180, r: 30 },
        { id: 'back', part: '등', x: 150, y: 170, r: 45 },
        { id: 'abs', part: '복부', x: 150, y: 195, r: 35 },
        { id: 'waist', part: '허리', x: 150, y: 235, r: 40 },
        { id: 'thigh_l', part: '다리', x: 135, y: 300, r: 45 },
        { id: 'thigh_r', part: '다리', x: 165, y: 300, r: 45 },
        { id: 'calf_l', part: '다리', x: 130, y: 410, r: 35 },
        { id: 'calf_r', part: '다리', x: 170, y: 410, r: 35 },
        { id: 'foot_l', part: '발', x: 130, y: 470, r: 25 },
        { id: 'foot_r', part: '발', x: 170, y: 470, r: 25 },
      ]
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
      return this.workoutList.reduce((sum, w) => {
        const duration = parseInt(w.duration);
        return sum + (isNaN(duration) ? 0 : duration);
      }, 0);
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
    openDetailModal(schedule) {
      this.selectedSchedule = { ...schedule };
      // duration이 기본 옵션에 없으면 custom으로 처리
      const standardOptions = [null, 0, 10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 110, 120];
      if (schedule.duration !== null && schedule.duration !== undefined && !standardOptions.includes(schedule.duration)) {
        this.showCustomDuration = true;
        this.customDurationInput = schedule.duration.toString();
        this.selectedSchedule.duration = 'custom';
      }
      this.showDetailModal = true;
    },
    closeDetailModal() {
      this.showDetailModal = false;
      this.selectedSchedule = null;
      this.showCustomDuration = false;
      this.customDurationInput = '';
    },
    handleDurationChange() {
      if (this.selectedSchedule.duration === 'custom') {
        this.showCustomDuration = true;
      } else {
        this.showCustomDuration = false;
        this.customDurationInput = '';
      }
    },
    async updateSchedule() {
      try {
        // 직접입력 처리
        if (this.selectedSchedule.duration === 'custom') {
          const customValue = parseInt(this.customDurationInput);
          if (isNaN(customValue) || customValue < 0) {
            alert('올바른 운동 시간을 입력해주세요.');
            return;
          }
          this.selectedSchedule.duration = customValue;
        }
        
        await axios.put(`http://localhost:8088/api/schedules/${this.selectedSchedule.id}`, this.selectedSchedule, { withCredentials: true });
        alert('스케줄이 수정되었습니다.');
        this.closeDetailModal();
        await this.loadSchedules();
      } catch (error) {
        console.error('스케줄 수정 실패:', error);
        alert('스케줄 수정에 실패했습니다.');
      }
    },
    async deleteSchedule() {
      if (!confirm('이 스케줄을 삭제하시겠습니까?')) return;
      
      try {
        await axios.delete(`http://localhost:8088/api/schedules/${this.selectedSchedule.id}`, { withCredentials: true });
        alert('스케줄이 삭제되었습니다.');
        this.closeDetailModal();
        await this.loadSchedules();
      } catch (error) {
        console.error('스케줄 삭제 실패:', error);
        alert('스케줄 삭제에 실패했습니다.');
      }
    },
    async generateReport() {
      this.showReportModal = true;
      this.reportLoading = true;
      this.reportContent = '';
      
      try {
        // 사용자 정보 및 통계 데이터 수집
        const userInfo = this.userProfile ? `
- 나이: ${this.userProfile.age || '미입력'}세
- 성별: ${this.userProfile.gender || '미입력'}
- 신장: ${this.userProfile.height || '미입력'}cm
- 체중: ${this.userProfile.weight || '미입력'}kg
- BMI: ${this.calculateBMI()}
` : '사용자 정보 없음';

        const statsInfo = `
- 총 운동 횟수: ${this.totalWorkouts}회
- 총 운동 시간: ${this.totalDuration}분
- 완료한 운동: ${this.completedWorkouts}회
- 부위별 운동 점수(높을수록 많이 함): ${JSON.stringify(this.bodyPartStats)}
`;

        const message = `[CONTEXT:workout-stats-report]
나의 신체 정보와 운동 기록을 바탕으로 종합 분석 리포트를 작성해줘.

[신체 정보]
${userInfo}

[운동 기록]
${statsInfo}
`;

        const response = await axios.post('http://localhost:8088/api/chatbot/chat', {
          message: message,
          userId: this.userId
        }, { withCredentials: true });
        
        if (response.data && response.data.response) {
          this.reportContent = response.data.response;
          this.parseReport(this.reportContent);
        } else {
          this.reportContent = '리포트를 생성하지 못했습니다. 다시 시도해주세요.';
          this.parsedReport = null;
        }
      } catch (error) {
        console.error('리포트 생성 실패:', error);
        let errorMsg = '오류가 발생했습니다. 잠시 후 다시 시도해주세요.';
        if (error.response && error.response.data) {
            errorMsg += '\n(' + (error.response.data.message || error.message) + ')';
        } else {
            errorMsg += '\n(' + error.message + ')';
        }
        this.reportContent = errorMsg;
        this.parsedReport = null;
      } finally {
        this.reportLoading = false;
      }
    },
    parseReport(markdown) {
      try {
        const result = {
          bmiAnalysis: '',
          recommendations: [],
          recentAnalysis: '',
          bodyPartBalance: '',
          advice: '',
          motivation: ''
        };

        // 1. BMI 분석
        const bmiMatch = markdown.match(/\*\*BMI 분석:\*\*\s*([\s\S]*?)(?=\n\s*-\s*\*\*추천 운동)/);
        if (bmiMatch) result.bmiAnalysis = bmiMatch[1].trim().replace(/^- /, '').trim();

        // 2. 추천 운동
        const recommendMatch = markdown.match(/\*\*추천 운동:\*\*\s*([\s\S]*?)(?=\n\s*### 2)/);
        if (recommendMatch) {
          const recommendText = recommendMatch[1];
          // 숫자. **제목** 형식으로 분리
          const exercises = recommendText.split(/\d+\.\s+\*\*/).slice(1);
          
          result.recommendations = exercises.map(ex => {
            // 제목과 설명 분리 (**)
            const parts = ex.split('**');
            let title = parts[0].trim();
            // 제목 끝에 콜론이 있으면 제거
            if (title.endsWith(':')) title = title.slice(0, -1);
            
            let desc = '';
            if (parts.length > 1) {
                // 나머지 부분을 모두 설명으로 합침
                desc = parts.slice(1).join('**').trim();
                // 설명 앞의 콜론, 줄바꿈, 대시, 공백 제거
                desc = desc.replace(/^[:\s\n-]+/, '').trim();
            }
            
            return { title, desc };
          });
        }

        // 3. 최근 운동 기록 분석 (총평)
        const reviewMatch = markdown.match(/\*\*총평:\*\*\s*([\s\S]*?)(?=\n\s*-\s*\*\*부위별 밸런스)/);
        if (reviewMatch) result.recentAnalysis = reviewMatch[1].trim().replace(/^- /, '').trim();

        // 4. 부위별 밸런스
        const balanceMatch = markdown.match(/\*\*부위별 밸런스:\*\*\s*([\s\S]*?)(?=\n\s*### 3)/);
        if (balanceMatch) result.bodyPartBalance = balanceMatch[1].trim().replace(/^- /, '').trim();

        // 5. 전문가의 조언
        const adviceSection = markdown.split('### 3. 전문가의 조언')[1];
        if (adviceSection) {
          const adviceMatch = adviceSection.match(/- \*\*부족한 부분 보완:\*\*\s*([\s\S]*?)(?=\n\s*-\s*\*\*동기 부여)/);
          if (adviceMatch) result.advice = adviceMatch[1].trim().replace(/^- /, '').trim();
          else {
             // Fallback if format is slightly different
             const lines = adviceSection.split('\n').filter(l => l.trim().startsWith('-'));
             if(lines.length > 0) result.advice = lines[0].replace(/^- /, '').trim();
          }

          const motivationMatch = adviceSection.match(/- \*\*동기 부여 메시지:\*\*\s*([\s\S]*)/);
          if (motivationMatch) result.motivation = motivationMatch[1].trim().replace(/^- /, '').replace(/"/g, '').trim();
          else {
             const lines = adviceSection.split('\n').filter(l => l.trim().startsWith('-'));
             if(lines.length > 1) result.motivation = lines[lines.length-1].replace(/^- /, '').trim();
          }
        }

        this.parsedReport = result;
      } catch (e) {
        console.error('Report parsing error:', e);
        this.parsedReport = null; // Fallback to raw text
      }
    },
    closeReportModal() {
      this.showReportModal = false;
    },
    async checkLogin() {
      try {
        const response = await axios.get('http://localhost:8088/api/users/session', { withCredentials: true });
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
        const response = await axios.get(`http://localhost:8088/api/schedules/user/${this.userId}`, { withCredentials: true });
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
        const exerciseName = schedule.exercise || '';
        
        // 유산소 운동 체크 (수영, 축구, 농구, 태권도, 테니스, 탁구, 러닝, 베드민턴)
        const cardioExercises = ['수영', '축구', '농구', '태권도', '테니스', '탁구', '러닝', '베드민턴'];
        const isCardio = cardioExercises.some(ex => exerciseName.includes(ex));

        if (isCardio) {
            parts.push('유산소');
        }
        
        // 항상 상세 부위로 매핑
        if (bodyPart === '전신') {
          parts.push(...['목', '어깨', '팔', '가슴', '복부', '등', '허리', '다리', '발']);
        } 
        else if (bodyPart === '상체') {
          parts.push(...['목', '어깨', '팔', '가슴', '등', '복부', '허리']);
        }
        else if (bodyPart === '하체') {
          parts.push(...['다리', '발']);
        }
        else if (['목', '팔', '어깨', '가슴', '복부', '허리', '등'].includes(bodyPart)) {
          parts.push(bodyPart);
        }
        else if (bodyPart === '다리') {
          parts.push(...['다리', '발']);
        }
        else if (bodyPart === '발') {
          parts.push(bodyPart);
        }
        else {
          // 기타 부위이면서 유산소가 아닌 경우에만 추가 (중복 방지)
          if (!isCardio) {
             parts.push(bodyPart);
          }
        }
        
        // 중복 제거 (Set 사용)
        parts = [...new Set(parts)];
        
        // 각 부위에 카운트와 시간 추가
        parts.forEach(part => {
          if (!bodyPartData[part]) {
            bodyPartData[part] = { count: 0, totalDuration: 0 };
          }
          bodyPartData[part].count += 1;
          const duration = parseInt(schedule.duration);
          bodyPartData[part].totalDuration += (isNaN(duration) ? 0 : duration);
        });
      });
      
      // 부위별 점수 계산 (횟수 우선, 시간은 보조)
      const bodyPartScores = {};
      Object.keys(bodyPartData).forEach(part => {
        const data = bodyPartData[part];
        bodyPartScores[part] = data.count * 1000 + data.totalDuration;
      });
      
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
    getHeatOpacity(part) {
      const score = this.bodyPartStats[part] || 0;
      if (score === 0) return 0;
      
      const scores = Object.values(this.bodyPartStats);
      if (scores.length === 0) return 0;
      
      const maxScore = Math.max(...scores);
      // 최대 점수 대비 비율 (0.2 ~ 0.9 범위로 조정하여 너무 흐리거나 진하지 않게)
      return 0.2 + (score / maxScore) * 0.7;
    },
    getBodyPartColor(part) {
      // 테이블 등에서 사용되는 기존 메서드 유지 (단순 색상 반환)
      const score = this.bodyPartStats[part] || 0;
      if (score === 0) return '#6c757d'; // 회색
      return '#ff4444'; // 빨간색
    },
    getBodyPartStroke(part) {
      return '#dee2e6';
    },
    highlightPart(part) {
      // 기능 제거
    },
    unhighlightPart() {
      // 기능 제거
    },
    showBodyPartDetails(part) {
      // 기능 제거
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
        await axios.put(`http://localhost:8088/api/schedules/${scheduleId}/complete`, {}, { withCredentials: true });
        // 상태 업데이트를 위해 스케줄 다시 로드
        await this.loadSchedules();
      } catch (error) {
        console.error('완료 상태 변경 실패:', error);
        alert('완료 상태 변경에 실패했습니다.');
      }
    },
    async loadUserProfile() {
      try {
        const response = await axios.get('http://localhost:8088/api/users/profile/me', { withCredentials: true });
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
    getRadarPoints() {
      if (!this.bodyPartStats) return '';
      
      // 6축 데이터 매핑
      const stats = this.bodyPartStats;
      const categories = [
        { key: 'upper', parts: ['어깨', '팔', '목'] },
        { key: 'chest', parts: ['가슴'] },
        { key: 'back', parts: ['등', '허리'] },
        { key: 'core', parts: ['복부'] },
        { key: 'lower', parts: ['다리', '발'] },
        { key: 'cardio', parts: ['유산소', '전신'] }
      ];
      
      const scores = categories.map(cat => {
        return cat.parts.reduce((sum, part) => sum + (stats[part] || 0), 0);
      });
      
      const maxScore = Math.max(...scores, 1000); // 최소 1000점 기준
      const center = { x: 100, y: 100 };
      const radius = 80;
      
      const points = scores.map((score, index) => {
        const angle = (Math.PI / 3) * index - (Math.PI / 2); // -90도에서 시작 (12시 방향)
        const value = Math.min(score / maxScore, 1); // 최대 1.0
        const r = value * radius;
        const x = center.x + r * Math.cos(angle);
        const y = center.y + r * Math.sin(angle);
        return `${x},${y}`;
      });
      
      return points.join(' ');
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
.stats-page-container {
  max-width: 1200px;
}

.cursor-pointer {
  cursor: pointer;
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
}

.custom-modal-width {
  max-width: 600px;
  width: 90%;
}

.text-sub {
  color: #6c757d;
  font-weight: 400;
}

/* Card Styles */
.card {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.card:hover {
  transform: translateY(-2px);
  box-shadow: 0 .5rem 1rem rgba(0,0,0,.08) !important;
}

/* Button Group */
.btn-group .btn {
  border: 1px solid #e9ecef;
  font-weight: 500;
  color: #6c757d;
}

.btn-group .btn:hover {
  background-color: #f8f9fa;
  color: #212529;
}

.btn-group .btn.active-period {
  background-color: var(--primary-color, #0d6efd);
  color: white;
  border-color: var(--primary-color, #0d6efd);
  box-shadow: 0 2px 4px rgba(13, 110, 253, 0.2);
}

/* Body SVG Styles */
.body-svg {
  max-width: 100%;
  height: auto;
  filter: drop-shadow(0 4px 6px rgba(0,0,0,0.05));
}

.body-part {
  cursor: pointer;
  transition: all 0.3s ease;
}

.body-part:hover {
  filter: brightness(0.95);
}

/* Gradient Bar */
.gradient-bar-container {
  height: 8px;
  background-color: #e9ecef;
  border-radius: 4px;
  overflow: hidden;
}

.gradient-bar {
  width: 100%;
  height: 100%;
  background: linear-gradient(to right, #3b82f6, #ef4444);
}

/* Table Styles */
.table > :not(caption) > * > * {
  padding: 1rem 0.75rem;
  border-bottom-color: #f1f3f5;
}

.table-hover tbody tr:hover {
  background-color: #f8f9fa;
}

.btn-soft-success {
  background-color: rgba(25, 135, 84, 0.1);
  color: #198754;
  font-weight: 600;
}

.btn-soft-success:hover {
  background-color: #198754;
  color: white;
}

.btn-soft-secondary {
  background-color: rgba(108, 117, 125, 0.1);
  color: #6c757d;
  font-weight: 600;
}

.btn-soft-secondary:hover {
  background-color: #6c757d;
  color: white;
}

/* Pagination */
.page-link {
  color: #6c757d;
  background-color: transparent;
  transition: all 0.2s;
}

.page-link:hover {
  background-color: #e9ecef;
  color: #212529;
}

.page-item.active .page-link {
  background-color: var(--primary-color, #0d6efd);
  color: white;
  box-shadow: 0 2px 4px rgba(13, 110, 253, 0.3);
}

.page-item.disabled .page-link {
  color: #adb5bd;
  background-color: transparent;
}

/* Chart & Legend */
.chart-container {
  position: relative;
  width: 100%;
  max-width: 300px;
}

.custom-scrollbar {
  max-height: 300px;
  overflow-y: auto;
}

.custom-scrollbar::-webkit-scrollbar {
  width: 4px;
}

.custom-scrollbar::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.custom-scrollbar::-webkit-scrollbar-thumb {
  background: #ccc;
  border-radius: 4px;
}

.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #aaa;
}

.legend-row {
  transition: background-color 0.2s;
}

.legend-row:hover {
  background-color: #f8f9fa;
}

.legend-color-box {
  width: 12px;
  height: 12px;
  border-radius: 3px;
  margin-right: 8px;
}

.x-small {
  font-size: 0.75rem;
}

/* BMI Colors */
.text-success { color: #198754 !important; }
.text-warning { color: #ffc107 !important; }
.text-danger { color: #dc3545 !important; }
.text-info { color: #0dcaf0 !important; }

/* Report Modal Styles */
.hover-lift {
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.hover-lift:hover {
  transform: translateY(-3px);
  box-shadow: 0 .5rem 1rem rgba(0,0,0,.15)!important;
}
.transition-all {
  transition: all 0.3s ease;
}
.bg-primary-subtle {
  background-color: #cfe2ff;
  background-color: var(--bs-primary-bg-subtle, #cfe2ff);
}
.advice-box {
  background: linear-gradient(135deg, #0d6efd 0%, #0a58ca 100%);
}
.radar-chart-container svg {
  overflow: visible;
}

/* Custom Modal Width */
@media (min-width: 1200px) {
  .custom-modal-width {
    max-width: 1600px !important;
    width: 95% !important;
  }
}
</style>
