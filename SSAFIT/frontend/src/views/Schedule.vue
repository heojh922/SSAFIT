<template>
  <div class="schedule-page-container container py-5">
    <!-- Header Section -->
    <div class="text-center mb-5">
      <span class="badge rounded-pill bg-white text-primary mb-3 shadow-sm px-3 py-2 fw-bold">My Workout Plan</span>
      <h1 class="display-5 fw-bold mb-3">나만의 운동 스케줄</h1>
      <p class="text-sub lead">체계적인 계획으로 건강한 습관을 만들어보세요.</p>
    </div>

    <!-- 달력 -->
    <div class="calendar-card card border-0 shadow-sm mb-5">
      <div class="card-header bg-white border-0 py-4 px-4 d-flex justify-content-between align-items-center">
        <button class="btn btn-light btn-circle shadow-sm" @click="previousMonth">
          <i class="bi bi-chevron-left">&lt;</i>
        </button>
        <h3 class="mb-0 fw-bold text-main">{{ currentYear }}년 {{ currentMonth }}월</h3>
        <button class="btn btn-light btn-circle shadow-sm" @click="nextMonth">
          <i class="bi bi-chevron-right">&gt;</i>
        </button>
      </div>
      <div class="card-body p-4">
        <div class="table-responsive">
          <table class="table table-bordered mb-0 calendar-table">
            <thead>
              <tr class="text-center">
                <th class="text-danger py-3">일</th>
                <th class="py-3">월</th>
                <th class="py-3">화</th>
                <th class="py-3">수</th>
                <th class="py-3">목</th>
                <th class="py-3">금</th>
                <th class="text-primary py-3">토</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="week in calendar" :key="week[0]?.date">
                <td v-for="day in week" :key="day?.date" 
                    class="calendar-day"
                    :class="{ 
                      'other-month': day?.isOtherMonth, 
                      'today': day?.isToday, 
                      'has-schedule': day?.hasSchedule 
                    }"
                    @click="selectDate(day)">
                  <div class="day-header d-flex justify-content-between align-items-start">
                    <span class="day-number" :class="{ 'text-danger': day?.dayOfWeek === 0, 'text-primary': day?.dayOfWeek === 6 }">
                      {{ day?.day }}
                    </span>
                    <span v-if="day?.isToday" class="badge bg-primary rounded-pill today-badge">Today</span>
                  </div>
                  
                  <div v-if="day?.schedules?.length > 0" class="schedules mt-2">
                    <div v-for="schedule in day.schedules.slice(0, 3)" :key="schedule.id" 
                         class="schedule-item mb-1"
                         :class="{ 'completed': schedule.completed }"
                         @click.stop="openDetailModal(schedule)">
                      <div class="d-flex justify-content-between align-items-center">
                        <span class="schedule-text text-truncate">
                          {{ schedule.exercise }}
                        </span>
                        <div class="checkbox-wrapper" @click.stop="toggleComplete(schedule.id)">
                          <input type="checkbox" 
                                 :checked="schedule.completed"
                                 class="form-check-input schedule-checkbox"
                                 readonly>
                        </div>
                      </div>
                    </div>
                    <div v-if="day.schedules.length > 3" class="more-schedules text-center text-muted small">
                      +{{ day.schedules.length - 3 }} more
                    </div>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>

    <!-- 스케줄 추가 모달 -->
    <div v-if="showAddModal" class="modal-backdrop-custom">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow-lg rounded-4">
          <div class="modal-header border-0 p-5 pb-0">
            <h5 class="modal-title fw-bold">💪 운동 스케줄 추가</h5>
            <button type="button" class="btn-close" @click="closeAddModal"></button>
          </div>
          <div class="modal-body p-5">
            <p class="text-muted mb-4">{{ selectedDateStr }}의 계획을 세워보세요.</p>
            
            <div class="mb-4">
              <label class="form-label fw-bold">운동 종목</label>
              <select v-model="newSchedule.exercise" class="form-select form-select-lg bg-light border-0">
                <option value="">선택하세요</option>
                <option v-for="ex in allExercises" :key="ex" :value="ex">{{ ex }}</option>
              </select>
            </div>
            
            <div class="mb-4">
              <label class="form-label fw-bold">운동 부위</label>
              <select v-model="newSchedule.bodyPart" class="form-select form-select-lg bg-light border-0">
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
          </div>
          <div class="modal-footer border-0 pt-0 px-5 pb-5 justify-content-end gap-2">
            <button type="button" class="btn btn-primary btn-lg rounded-3 px-4" @click="addSchedule">추가</button>
            <button type="button" class="btn btn-light btn-lg rounded-3 px-4" @click="closeAddModal">취소</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 스케줄 상세/수정 모달 -->
    <div v-if="showDetailModal" class="modal-backdrop-custom">
      <div class="modal-dialog modal-dialog-centered custom-modal-width">
        <div class="modal-content border-0 shadow-lg rounded-4">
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
  </div>
</template>

<script>
import axios from 'axios'
import { EXERCISES } from '@/constants/exercises'

export default {
  name: 'Schedule',
  data() {
    return {
      currentYear: new Date().getFullYear(),
      currentMonth: new Date().getMonth() + 1,
      calendar: [],
      schedules: [],
      showAddModal: false,
      showDetailModal: false,
      selectedDate: null,
      newSchedule: {
        exercise: '',
        bodyPart: '',
        date: null,
        duration: null
      },
      selectedSchedule: null,
      showCustomDuration: false,
      customDurationInput: '',
      allExercises: EXERCISES
    }
  },
  computed: {
    selectedDateStr() {
      if (!this.selectedDate) return ''
      return `${this.selectedDate.getFullYear()}년 ${this.selectedDate.getMonth() + 1}월 ${this.selectedDate.getDate()}일`
    }
  },
  watch: {
    // 라우트 쿼리 변경 감지 (챗봇에서 스케줄 추가/삭제 시)
    '$route.query': {
      handler(newQuery, oldQuery) {
        // 쿼리가 변경되면 스케줄 다시 로드
        if (newQuery.date || newQuery.refresh) {
          console.log('스케줄 페이지: 쿼리 변경 감지, 스케줄 리로드')
          this.loadSchedules().then(() => {
            this.generateCalendar()
          })
        }
      },
      deep: true
    }
  },
  async mounted() {
    await this.loadSchedules()
    this.generateCalendar()
    
    // 챗봇에서 전달된 쿼리 파라미터 처리
    if (this.$route.query.exercise) {
      const { exercise, duration, date } = this.$route.query
      
      // 스케줄 추가 모달 열기
      const targetDate = date ? new Date(date) : new Date()
      this.selectDate({ date: targetDate, isOtherMonth: false })
      
      // 필드 자동 채우기
      this.newSchedule.exercise = exercise
      if (duration) {
        this.newSchedule.duration = parseInt(duration)
      }
      
      // 사용자에게 확인 요청
      this.$nextTick(() => {
        if (confirm(`${exercise} 운동을 추가하시겠습니까?`)) {
          // 자동으로 추가하지 않고 모달을 열어서 확인할 수 있도록 함
        } else {
          this.closeAddModal()
        }
      })
    }
  },
  methods: {
    async loadSchedules() {
      try {
        const response = await axios.get('/api/schedules', { withCredentials: true })
        this.schedules = response.data
      } catch (error) {
        console.error('스케줄 로드 실패:', error)
        if (error.response?.status === 401) {
          this.$router.push('/auth?redirect=/schedule')
        }
      }
    },
    generateCalendar() {
      const year = this.currentYear
      const month = this.currentMonth
      const firstDay = new Date(year, month - 1, 1)
      const lastDay = new Date(year, month, 0)
      const prevLastDay = new Date(year, month - 1, 0)
      
      const firstDayOfWeek = firstDay.getDay()
      const lastDate = lastDay.getDate()
      const prevLastDate = prevLastDay.getDate()
      
      const calendar = []
      let week = []
      
      // 이전 달 날짜
      for (let i = firstDayOfWeek - 1; i >= 0; i--) {
        const day = prevLastDate - i
        const date = new Date(year, month - 2, day)
        week.push(this.createDayObject(date, day, true))
      }
      
      // 현재 달 날짜
      for (let day = 1; day <= lastDate; day++) {
        const date = new Date(year, month - 1, day)
        week.push(this.createDayObject(date, day, false))
        
        if (week.length === 7) {
          calendar.push(week)
          week = []
        }
      }
      
      // 다음 달 날짜
      if (week.length > 0) {
        for (let day = 1; week.length < 7; day++) {
          const date = new Date(year, month, day)
          week.push(this.createDayObject(date, day, true))
        }
        calendar.push(week)
      }
      
      this.calendar = calendar
    },
    createDayObject(date, day, isOtherMonth) {
      const today = new Date()
      const isToday = date.toDateString() === today.toDateString()
      
      // 로컬 날짜를 YYYY-MM-DD 형식으로 변환 (시간대 문제 방지)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const dayStr = String(date.getDate()).padStart(2, '0')
      const dateStr = `${year}-${month}-${dayStr}`
      
      const daySchedules = this.schedules.filter(s => s.date === dateStr)
      
      return {
        date: dateStr,
        day: day,
        isOtherMonth: isOtherMonth,
        isToday: isToday,
        hasSchedule: daySchedules.length > 0,
        schedules: daySchedules,
        fullDate: date
      }
    },
    selectDate(day) {
      if (!day || day.isOtherMonth) return
      this.selectedDate = day.fullDate
      
      // 로컬 날짜를 YYYY-MM-DD 형식으로 변환
      const year = day.fullDate.getFullYear()
      const month = String(day.fullDate.getMonth() + 1).padStart(2, '0')
      const dayStr = String(day.fullDate.getDate()).padStart(2, '0')
      this.newSchedule.date = `${year}-${month}-${dayStr}`
      
      this.showAddModal = true
    },
    closeAddModal() {
      this.showAddModal = false
      this.newSchedule = {
        exercise: '',
        bodyPart: '',
        date: null,
        duration: null
      }
      this.availableExercises = []
    },
    async addSchedule() {
      if (!this.newSchedule.exercise) {
        alert('운동을 선택해주세요.')
        return
      }
      
      try {
        await axios.post('/api/schedules', this.newSchedule, { withCredentials: true })
        alert('스케줄이 추가되었습니다.')
        this.closeAddModal()
        await this.loadSchedules()
        this.generateCalendar()
      } catch (error) {
        console.error('스케줄 추가 실패:', error)
        alert('스케줄 추가에 실패했습니다.')
      }
    },
    openDetailModal(schedule) {
      this.selectedSchedule = { ...schedule }
      // duration이 기본 옵션에 없으면 custom으로 처리
      const standardOptions = [null, 0, 10, 20, 30, 40, 50, 60, 70, 80, 90, 100, 110, 120]
      if (schedule.duration !== null && schedule.duration !== undefined && !standardOptions.includes(schedule.duration)) {
        this.showCustomDuration = true
        this.customDurationInput = schedule.duration.toString()
        this.selectedSchedule.duration = 'custom'
      }
      this.showDetailModal = true
    },
    closeDetailModal() {
      this.showDetailModal = false
      this.selectedSchedule = null
      this.showCustomDuration = false
      this.customDurationInput = ''
    },
    async updateSchedule() {
      try {
        // 직접입력 처리
        if (this.selectedSchedule.duration === 'custom') {
          const customValue = parseInt(this.customDurationInput)
          if (isNaN(customValue) || customValue < 0) {
            alert('올바른 운동 시간을 입력해주세요.')
            return
          }
          this.selectedSchedule.duration = customValue
        }
        
        await axios.put(`/api/schedules/${this.selectedSchedule.id}`, this.selectedSchedule, { withCredentials: true })
        alert('스케줄이 수정되었습니다.')
        this.closeDetailModal()
        await this.loadSchedules()
        this.generateCalendar()
      } catch (error) {
        console.error('스케줄 수정 실패:', error)
        alert('스케줄 수정에 실패했습니다.')
      }
    },
    async deleteSchedule() {
      if (!confirm('이 스케줄을 삭제하시겠습니까?')) return
      
      try {
        await axios.delete(`/api/schedules/${this.selectedSchedule.id}`, { withCredentials: true })
        alert('스케줄이 삭제되었습니다.')
        this.closeDetailModal()
        await this.loadSchedules()
        this.generateCalendar()
      } catch (error) {
        console.error('스케줄 삭제 실패:', error)
        alert('스케줄 삭제에 실패했습니다.')
      }
    },
    previousMonth() {
      if (this.currentMonth === 1) {
        this.currentMonth = 12
        this.currentYear--
      } else {
        this.currentMonth--
      }
      this.generateCalendar()
    },
    nextMonth() {
      if (this.currentMonth === 12) {
        this.currentMonth = 1
        this.currentYear++
      } else {
        this.currentMonth++
      }
      this.generateCalendar()
    },
    handleDurationChange() {
      if (this.selectedSchedule.duration === 'custom') {
        this.showCustomDuration = true
      } else {
        this.showCustomDuration = false
        this.customDurationInput = ''
      }
    },
    formatScheduleDate(dateString) {
      if (!dateString) return ''
      // LocalDate 형식 (YYYY-MM-DD)을 파싱하여 표시
      const parts = dateString.split('-')
      if (parts.length !== 3) return dateString
      
      const year = parts[0]
      const month = parseInt(parts[1])
      const day = parseInt(parts[2])
      
      return `${year}년 ${month}월 ${day}일`
    },
    async toggleComplete(scheduleId) {
      // 낙관적 업데이트: 즉시 UI 반영
      const schedule = this.schedules.find(s => s.id === scheduleId);
      if (schedule) {
        schedule.completed = !schedule.completed;
        this.generateCalendar(); // 즉시 달력 업데이트
      }
      
      try {
        await axios.put(`/api/schedules/${scheduleId}/complete`, {}, { withCredentials: true });
      } catch (error) {
        console.error('완료 상태 변경 실패:', error);
        // 실패 시 원래대로 되돌리기
        if (schedule) {
          schedule.completed = !schedule.completed;
          this.generateCalendar();
        }
        alert('완료 상태 변경에 실패했습니다.');
      }
    }
  }
}
</script>

<style scoped>
.schedule-page-container {
  max-width: 1200px;
}

.text-main {
  color: var(--text-main);
}

.text-sub {
  color: var(--text-sub);
}

.btn-circle {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.btn-circle:hover {
  background-color: var(--primary-color);
  color: white;
  transform: translateY(-2px);
}

.calendar-table {
  table-layout: fixed;
}

.calendar-day {
  height: 140px;
  vertical-align: top;
  cursor: pointer;
  padding: 8px;
  transition: background-color 0.2s;
}

.calendar-day:hover {
  background-color: #f8f9fa;
}

.calendar-day.other-month {
  opacity: 0.4;
  background-color: #fcfcfc;
}

.calendar-day.today {
  background-color: rgba(var(--primary-rgb), 0.05);
  border: 1px solid rgba(var(--primary-rgb), 0.2);
}

.day-number {
  font-weight: 600;
  font-size: 1.1rem;
  color: var(--text-main);
}

.today-badge {
  font-size: 0.7rem;
  padding: 4px 8px;
}

.schedule-item {
  background-color: white;
  border: 1px solid #e9ecef;
  padding: 4px 8px;
  border-radius: 6px;
  transition: all 0.2s;
  box-shadow: 0 1px 2px rgba(0,0,0,0.02);
}

.schedule-item:hover {
  border-color: var(--primary-color);
  transform: translateX(2px);
}

.schedule-item.completed {
  background-color: #f8f9fa;
  opacity: 0.7;
}

.schedule-item.completed .schedule-text {
  text-decoration: line-through;
  color: #adb5bd;
}

.schedule-text {
  font-size: 0.85rem;
  color: var(--text-main);
  font-weight: 500;
}

.checkbox-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 6px;
  cursor: pointer;
  border-radius: 50%;
  transition: all 0.2s;
  margin-left: 4px;
}

.checkbox-wrapper:hover {
  background-color: rgba(0, 0, 0, 0.1);
  transform: scale(1.1);
}

.schedule-checkbox {
  width: 16px;
  height: 16px;
  cursor: pointer;
  border-color: #dee2e6;
}

.schedule-checkbox:checked {
  background-color: var(--primary-color);
  border-color: var(--primary-color);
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
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(4px);
}

.modal-content {
  border: none;
  overflow: hidden;
  background-color: #ffffff;
}

.custom-modal-width {
  max-width: 1000px;
  width: 90%;
}

.form-select, .form-control {
  border-radius: 8px;
}

.form-select:focus, .form-control:focus {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 0.25rem rgba(var(--primary-rgb), 0.25);
}

/* 반응형 조정 */
@media (max-width: 768px) {
  .calendar-day {
    height: 100px;
    padding: 4px;
  }
  
  .day-number {
    font-size: 0.9rem;
  }
  
  .schedule-text {
    font-size: 0.75rem;
  }
  
  .today-badge {
    display: none;
  }
}
</style>
