<template>
  <div class="container mt-4">
    <h2 class="mb-4">운동 스케줄</h2>
    
    <!-- 달력 -->
    <div class="card mb-4">
      <div class="card-header bg-primary text-white d-flex justify-content-between align-items-center">
        <button class="btn btn-light btn-sm" @click="previousMonth">&lt; 이전</button>
        <h5 class="mb-0">{{ currentYear }}년 {{ currentMonth }}월</h5>
        <button class="btn btn-light btn-sm" @click="nextMonth">다음 &gt;</button>
      </div>
      <div class="card-body p-0">
        <table class="table table-bordered mb-0 calendar-table">
          <thead>
            <tr>
              <th class="text-center">일</th>
              <th class="text-center">월</th>
              <th class="text-center">화</th>
              <th class="text-center">수</th>
              <th class="text-center">목</th>
              <th class="text-center">금</th>
              <th class="text-center">토</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="week in calendar" :key="week[0]?.date">
              <td v-for="day in week" :key="day?.date" 
                  class="calendar-day"
                  :class="{ 'other-month': day?.isOtherMonth, 'today': day?.isToday, 'has-schedule': day?.hasSchedule }"
                  @click="selectDate(day)">
                <div class="day-number">{{ day?.day }}</div>
                <div v-if="day?.schedules?.length > 0" class="schedules">
                  <div v-for="schedule in day.schedules.slice(0, 3)" :key="schedule.id" 
                       class="schedule-item">
                    <div class="d-flex justify-content-between align-items-center gap-2">
                      <small class="schedule-text" @click.stop="openDetailModal(schedule)">
                        {{ schedule.exercise }} ({{ schedule.bodyPart }})
                      </small>
                      <div class="checkbox-wrapper" @click.stop="toggleComplete(schedule.id)">
                        <input type="checkbox" 
                               :checked="schedule.completed"
                               class="form-check-input schedule-checkbox"
                               :title="schedule.completed ? '완료' : '예정'"
                               readonly>
                      </div>
                    </div>
                  </div>
                  <small v-if="day.schedules.length > 3" class="text-muted">+{{ day.schedules.length - 3 }}개 더</small>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 스케줄 추가 모달 -->
    <div v-if="showAddModal" class="modal d-block" tabindex="-1" style="background-color: rgba(0,0,0,0.5);">
      <div class="modal-dialog">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">운동 스케줄 추가 - {{ selectedDateStr }}</h5>
            <button type="button" class="btn-close" @click="closeAddModal"></button>
          </div>
          <div class="modal-body">
            <div class="mb-3">
              <label class="form-label">운동</label>
              <select v-model="newSchedule.exercise" class="form-select">
                <option value="">선택하세요</option>
                <option v-for="ex in allExercises" :key="ex" :value="ex">{{ ex }}</option>
              </select>
            </div>
            <div class="mb-3">
              <label class="form-label">운동 부위</label>
              <select v-model="newSchedule.bodyPart" class="form-select">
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
        <div class="modal-footer">
          <button type="button" class="btn btn-primary" @click="addSchedule">추가</button>
          <button type="button" class="btn btn-secondary" @click="closeAddModal">취소</button>
        </div>
      </div>
    </div>
  </div>    <!-- 스케줄 상세/수정 모달 -->
    <div v-if="showDetailModal" class="modal d-block" tabindex="-1" style="background-color: rgba(0,0,0,0.5);">
      <div class="modal-dialog modal-lg">
        <div class="modal-content">
          <div class="modal-header">
            <h5 class="modal-title">운동 상세 기록</h5>
            <button type="button" class="btn-close" @click="closeDetailModal"></button>
          </div>
          <div class="modal-body">
            <div class="mb-3">
              <label class="form-label fw-bold">날짜</label>
              <p class="form-control-plaintext">{{ formatScheduleDate(selectedSchedule?.date) }}</p>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">상태</label>
              <div class="form-check form-switch">
                <input class="form-check-input" type="checkbox" v-model="selectedSchedule.completed" id="completedSwitch">
                <label class="form-check-label" for="completedSwitch">
                  {{ selectedSchedule.completed ? '완료' : '예정' }}
                </label>
              </div>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">운동</label>
              <select v-model="selectedSchedule.exercise" class="form-select">
                <option value="">선택하세요</option>
                <option v-for="ex in allExercises" :key="ex" :value="ex">{{ ex }}</option>
              </select>
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">운동 부위</label>
              <select v-model="selectedSchedule.bodyPart" class="form-select">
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
            <div class="mb-3">
              <label class="form-label fw-bold">운동 시간</label>
              <select v-model="selectedSchedule.duration" class="form-select" @change="handleDurationChange">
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
              <input v-if="showCustomDuration" v-model="customDurationInput" type="number" class="form-control mt-2" 
                     placeholder="운동 시간 (분)을 입력하세요" min="0">
            </div>
            <div class="mb-3">
              <label class="form-label fw-bold">상세 기록</label>
              <textarea v-model="selectedSchedule.detail" class="form-control" rows="10" 
                        placeholder="운동 강도, 세트 수, 느낀 점 등을 자유롭게 기록하세요..."></textarea>
            </div>
          </div>
          <div class="modal-footer">
            <button type="button" class="btn btn-primary" @click="updateSchedule">저장</button>
            <button type="button" class="btn btn-danger" @click="deleteSchedule">삭제</button>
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
.calendar-table {
  table-layout: fixed;
}

.calendar-day {
  height: 120px;
  vertical-align: top;
  cursor: pointer;
  padding: 5px;
  position: relative;
}

.calendar-day:hover {
  background-color: #f8f9fa;
}

.calendar-day.other-month {
  background-color: #f5f5f5;
  color: #999;
}

.calendar-day.today {
  background-color: #e3f2fd;
}

.calendar-day.has-schedule {
  background-color: #fff3cd;
}

.day-number {
  font-weight: bold;
  margin-bottom: 5px;
}

.schedules {
  font-size: 0.85rem;
}

.schedule-item {
  background-color: #d1ecf1;
  border-left: 3px solid #0dcaf0;
  padding: 2px 5px;
  margin-bottom: 2px;
  border-radius: 3px;
}

.schedule-text {
  flex: 1;
  cursor: pointer;
  padding: 2px 4px;
  border-radius: 3px;
  transition: background-color 0.2s;
}

.schedule-text:hover {
  background-color: rgba(0, 123, 255, 0.15);
  text-decoration: underline;
}

.checkbox-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 4px 6px;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.2s;
  min-width: 24px;
}

.checkbox-wrapper:hover {
  background-color: rgba(255, 193, 7, 0.3);
}

.schedule-checkbox {
  margin: 0;
  cursor: pointer;
  pointer-events: none;
  width: 16px;
  height: 16px;
}

.modal {
  display: block;
}
</style>
