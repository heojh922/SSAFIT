<template>
  <div class="map-page-container container py-5">
    <!-- Header Section -->
    <div class="text-center mb-5">
      <span class="badge rounded-pill bg-white text-primary mb-3 shadow-sm px-3 py-2 fw-bold">Location Finder</span>
      <h1 class="display-5 fw-bold mb-3">내 주변 운동 장소 찾기</h1>
      <p class="text-sub lead">원하는 지역과 운동 종목을 선택하여 최적의 장소를 찾아보세요.</p>
    </div>
    
    <!-- Filter Section -->
    <div class="filter-card card border-0 shadow-sm mb-5 p-4">
      <div class="row g-4 align-items-end">
        <!-- 지역 선택 -->
        <div class="col-md-5">
          <label class="form-label fw-bold text-main mb-2">지역 선택</label>
          <div class="input-group custom-input-group">
            <span class="input-group-text bg-light border-0 ps-3"><span class="fs-5">📍</span></span>
            <select v-model="selectedRegion" @change="onRegionChange" class="form-select border-0 bg-light py-3" :disabled="loadingLocation">
              <option value="">전체 지역</option>
              <option value="서울특별시">서울특별시</option>
              <option value="부산광역시">부산광역시</option>
              <option value="대구광역시">대구광역시</option>
              <option value="인천광역시">인천광역시</option>
              <option value="광주광역시">광주광역시</option>
              <option value="대전광역시">대전광역시</option>
              <option value="울산광역시">울산광역시</option>
              <option value="세종특별자치시">세종특별자치시</option>
              <option value="경기도">경기도</option>
              <option value="강원특별자치도">강원특별자치도</option>
              <option value="충청북도">충청북도</option>
              <option value="충청남도">충청남도</option>
              <option value="전라북도">전라북도</option>
              <option value="전라남도">전라남도</option>
              <option value="경상북도">경상북도</option>
              <option value="경상남도">경상남도</option>
              <option value="제주특별자치도">제주특별자치도</option>
            </select>
          </div>
        </div>
        
        <!-- 운동 종류 선택 -->
        <div class="col-md-5">
          <label class="form-label fw-bold text-main mb-2">운동 종류</label>
          <div class="input-group custom-input-group">
            <span class="input-group-text bg-light border-0 ps-3"><span class="fs-5">💪</span></span>
            <select v-model="selectedCategory" @change="searchPlaces" class="form-select border-0 bg-light py-3">
              <option value="">전체 종목</option>
              <option v-for="ex in allExercises" :key="ex" :value="ex">{{ ex }}</option>
            </select>
          </div>
        </div>

        <!-- 현재 위치 버튼 -->
        <div class="col-md-2">
           <button 
              v-if="currentLocation" 
              class="btn btn-primary w-100 py-3 fw-bold shadow-sm" 
              type="button" 
              @click="useCurrentLocation"
              :disabled="loadingLocation">
              <span v-if="loadingLocation" class="spinner-border spinner-border-sm me-1"></span>
              <span v-else>🎯 내 위치</span>
            </button>
        </div>
      </div>
      <div v-if="currentLocationAddress" class="mt-3 text-end">
         <small class="text-primary fw-bold bg-primary-light px-3 py-1 rounded-pill">
           현재 위치: {{ currentLocationAddress }}
         </small>
      </div>
    </div>
    
    <!-- 지도 영역 -->
    <div class="map-wrapper shadow-md mb-5 position-relative">
      <div id="map" style="width:100%; height:600px;"></div>
      <div class="map-overlay-badge">
        <span class="badge bg-dark text-white px-3 py-2 shadow">
          <span class="me-1">👆</span> 지도에서 마커를 클릭하여 상세 정보를 확인하세요
        </span>
      </div>
    </div>
    
    <!-- 로딩 상태 -->
    <div v-if="loadingPlaces" class="text-center my-5 py-5">
      <div class="spinner-border text-primary" role="status" style="width: 3rem; height: 3rem;">
        <span class="visually-hidden">Loading...</span>
      </div>
      <p class="mt-3 text-sub fw-bold">주변의 핫한 운동 장소를 찾고 있습니다...</p>
    </div>
    
    <!-- 장소 목록 -->
    <div v-else class="places-section">
      <div class="d-flex justify-content-between align-items-center mb-4">
        <h3 class="fw-bold m-0">검색 결과 <span class="text-primary">{{ displayedPlaces.length }}</span>곳</h3>
      </div>
      
      <div class="row g-4">
        <div v-for="place in displayedPlaces" :key="place.id || place.name" class="col-lg-4 col-md-6">
          <div class="place-card h-100 p-4" @click="focusPlace(place)">
            <div class="d-flex justify-content-between align-items-start mb-3">
              <span class="badge bg-primary-light text-primary px-3 py-2 rounded-pill fw-bold">{{ place.category }}</span>
              <small class="text-muted" v-if="place.distance">{{ place.distance }}km</small>
            </div>
            <h5 class="card-title fw-bold mb-2">{{ place.name }}</h5>
            <p class="text-sub mb-3 small"><i class="bi bi-geo-alt me-1"></i>{{ place.address }}</p>
            
            <div class="place-info-box bg-light p-3 rounded-3 mb-3">
              <div v-if="place.phone" class="mb-1 small">
                <span class="fw-bold me-2">📞</span> {{ place.phone }}
              </div>
              <div class="small">
                <span class="fw-bold me-2">⏰</span> {{ place.operatingHours }}
              </div>
            </div>
            
            <p v-if="place.description" class="text-sub small mb-0 text-truncate-2">
              {{ place.description }}
            </p>
          </div>
        </div>
      </div>
      
      <!-- 페이징 버튼 -->
      <div v-if="hasMorePages" class="text-center mt-5">
        <button 
          class="btn btn-outline-primary btn-lg px-5 rounded-pill fw-bold" 
          @click="loadMorePlaces"
          :disabled="loadingPlaces">
          <span v-if="loadingPlaces" class="spinner-border spinner-border-sm me-1"></span>
          더 보기
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import api from '../services/api'
import { EXERCISES } from '@/constants/exercises'

export default {
  name: 'Map',
  data() {
    return {
      map: null,
      markers: [],
      places: [],
      filteredPlaces: [],
      displayedPlaces: [],
      selectedRegion: '',
      selectedCategory: '',
      allExercises: EXERCISES,
      infoWindows: [],
      currentLocation: null,
      currentLocationAddress: '',
      loadingLocation: false,
      loadingPlaces: false,
      currentPage: 1,
      hasMorePages: false
    }
  },
  watch: {
    // 쿼리 파라미터 변경 감지
    '$route.query': {
      handler(newQuery) {
        console.log('쿼리 파라미터 변경 감지:', newQuery)
        
        // 운동 종류 업데이트
        if (newQuery.sport) {
          this.selectedCategory = newQuery.sport
        } else if (newQuery.category) {
          this.selectedCategory = newQuery.category
        }
        
        // 지역 업데이트
        if (newQuery.region && newQuery.region !== '현재위치') {
          this.selectedRegion = this.normalizeRegionName(newQuery.region)
          this.$nextTick(() => {
            this.searchPlaces()
          })
        } else if (newQuery.useCurrentLocation === 'true' || newQuery.useCurrentLocation === true) {
          // 현재 위치 자동 사용
          this.$nextTick(() => {
            if (window.naver && window.naver.maps) {
              this.autoUseCurrentLocation()
            }
          })
        } else if (this.selectedCategory) {
          this.$nextTick(() => {
            this.searchPlaces()
          })
        }
      },
      deep: true
    }
  },
  mounted() {
    this.loadNaverMapScript()
    
    // 챗봇에서 전달된 쿼리 파라미터 처리
    const query = this.$route.query
    
    if (query.sport) {
      this.selectedCategory = query.sport
    } else if (query.category) {
      this.selectedCategory = query.category
    }
    
    // 지역명 매핑 (간단한 지역명 -> 정식 지역명)
    if (query.region && query.region !== '현재위치') {
      this.selectedRegion = this.normalizeRegionName(query.region)
      this.$nextTick(() => {
        this.searchPlaces()
      })
    }
    
    // useCurrentLocation이 true면 자동으로 위치 권한 요청
    if (query.useCurrentLocation === 'true' || query.useCurrentLocation === true) {
      this.$nextTick(() => {
        // 지도가 로드되면 자동으로 현재 위치 사용
        setTimeout(() => {
          if (window.naver && window.naver.maps) {
            this.autoUseCurrentLocation()
          }
        }, 1000)
      })
    } else if (this.selectedCategory && !query.region) {
      this.$nextTick(() => {
        this.searchPlaces()
      })
    }
  },
  methods: {
    normalizeRegionName(region) {
      // 간단한 지역명을 정식 지역명으로 변환
      const regionMap = {
        '서울': '서울특별시',
        '부산': '부산광역시',
        '대구': '대구광역시',
        '인천': '인천광역시',
        '광주': '광주광역시',
        '대전': '대전광역시',
        '울산': '울산광역시',
        '세종': '세종특별자치시',
        '경기': '경기도',
        '강원': '강원특별자치도',
        '충북': '충청북도',
        '충남': '충청남도',
        '전북': '전라북도',
        '전남': '전라남도',
        '경북': '경상북도',
        '경남': '경상남도',
        '제주': '제주특별자치도'
      }
      
      // 매핑된 지역명이 있으면 반환, 없으면 원래 값 반환
      return regionMap[region] || region
    },
    
    loadNaverMapScript() {
      // 이미 로드되어 있는지 확인
      if (window.naver && window.naver.maps) {
        this.initMap()
        // 쿼리 파라미터 확인: 특정 지역이 지정되지 않았거나 useCurrentLocation이 true인 경우만 위치 허용 요청
        const query = this.$route.query
        const shouldRequestLocation = !query.region || query.region === '현재위치' || query.useCurrentLocation === 'true' || query.useCurrentLocation === true
        
        if (shouldRequestLocation) {
          this.requestLocationPermission()
        }
        return
      }
      
      // 네이버 클라우드 플랫폼 MAPS API 스크립트 로드 (ncpKeyId 사용)
      const script = document.createElement('script')
      script.type = 'text/javascript'
      script.src = 'https://oapi.map.naver.com/openapi/v3/maps.js?ncpKeyId=4lkbigsegl&submodules=geocoder'
      script.onload = () => {
        if (window.naver && window.naver.maps) {
          console.log('네이버 지도 API 로드 성공')
          this.initMap()
          
          // 쿼리 파라미터 확인: 특정 지역이 지정되지 않았거나 useCurrentLocation이 true인 경우만 위치 허용 요청
          const query = this.$route.query
          const shouldRequestLocation = !query.region || query.region === '현재위치' || query.useCurrentLocation === 'true' || query.useCurrentLocation === true
          
          if (shouldRequestLocation) {
            this.requestLocationPermission()
          }
        } else {
          console.error('네이버 지도 API 로드 실패')
          alert('네이버 지도 API 인증에 실패했습니다.\n\n확인사항:\n1. 네이버 클라우드 플랫폼 MAPS에서 Client ID가 정확한지 확인\n2. Web 서비스 URL에 http://localhost:5174 등록 확인\n3. Maps 서비스 활성화 확인')
        }
      }
      script.onerror = () => {
        console.error('네이버 지도 API 스크립트 로드 실패')
        alert('지도를 불러올 수 없습니다.\n네이버 클라우드 플랫폼 MAPS API 인증 정보를 확인해주세요.')
      }
      document.head.appendChild(script)
    },
    
    requestLocationPermission() {
      if (!navigator.geolocation) {
        console.log('이 브라우저는 위치 정보를 지원하지 않습니다.')
        return
      }
      
      // 위치 정보 권한 요청
      if (confirm('현재 위치를 사용하여 근처의 운동 장소를 찾으시겠습니까?')) {
        this.getCurrentLocation()
      }
    },
    
    getCurrentLocation() {
      this.loadingLocation = true
      
      console.log('위치 정보 요청 시작...')
      
      navigator.geolocation.getCurrentPosition(
        (position) => {
          this.currentLocation = {
            lat: position.coords.latitude,
            lng: position.coords.longitude
          }
          
          console.log('✅ 위치 정보 가져오기 성공:', this.currentLocation)
          
          // 지도 중심을 현재 위치로 이동
          if (this.map) {
            this.map.setCenter(new window.naver.maps.LatLng(this.currentLocation.lat, this.currentLocation.lng))
            console.log('지도 중심 이동 완료')
          }
          
          // 역지오코딩으로 주소 가져오기
          this.getAddressFromCoords(this.currentLocation.lat, this.currentLocation.lng)
          
          this.loadingLocation = false
        },
        (error) => {
          console.error('❌ 위치 정보 오류:', error)
          console.error('오류 코드:', error.code)
          console.error('오류 메시지:', error.message)
          
          let errorMessage = '위치 정보를 가져올 수 없습니다.\n\n'
          
          switch(error.code) {
            case error.PERMISSION_DENIED:
              errorMessage += '위치 권한이 거부되었습니다.\n브라우저 설정에서 위치 권한을 허용해주세요.'
              break
            case error.POSITION_UNAVAILABLE:
              errorMessage += '위치 정보를 사용할 수 없습니다.\nGPS나 네트워크 연결을 확인해주세요.'
              break
            case error.TIMEOUT:
              errorMessage += '위치 정보 요청 시간이 초과되었습니다.\n다시 시도해주세요.'
              break
            default:
              errorMessage += '알 수 없는 오류가 발생했습니다.'
          }
          
          alert(errorMessage)
          this.loadingLocation = false
        },
        {
          enableHighAccuracy: false,  // true로 하면 GPS를 사용해 느릴 수 있음
          timeout: 10000,  // 10초로 증가
          maximumAge: 0
        }
      )
    },
    
    getAddressFromCoords(lat, lng) {
      console.log('역지오코딩 시작:', lat, lng)
      
      if (!window.naver || !window.naver.maps || !window.naver.maps.Service) {
        console.warn('⚠️ 네이버 지도 서비스가 로드되지 않았습니다. Reverse Geocoding을 건너뜁니다.')
        this.currentLocationAddress = `위도: ${lat.toFixed(4)}, 경도: ${lng.toFixed(4)}`
        return
      }
      
      try {
        console.log('Reverse Geocoding API 호출 중...')
        
        window.naver.maps.Service.reverseGeocode({
          coords: new window.naver.maps.LatLng(lat, lng),
          orders: [
            window.naver.maps.Service.OrderType.ADDR,
            window.naver.maps.Service.OrderType.ROAD_ADDR
          ].join(',')
        }, (status, response) => {
          console.log('Reverse Geocoding 응답 상태:', status)
          console.log('Reverse Geocoding 응답:', response)
          
          if (status === window.naver.maps.Service.Status.ERROR) {
            console.error('❌ 역지오코딩 실패 - Reverse Geocoding API가 활성화되지 않았을 수 있습니다.')
            this.currentLocationAddress = `위도: ${lat.toFixed(4)}, 경도: ${lng.toFixed(4)}`
            // alert를 제거하여 사용자 경험 개선
            console.warn('주소 정보를 가져올 수 없어 좌표로 표시합니다.')
            return
          }
          
          if (response.v2.results.length > 0) {
            const result = response.v2.results[0]
            const address = result.region.area1.name + ' ' + result.region.area2.name
            this.currentLocationAddress = address
            
            // 지역 자동 선택
            const region = result.region.area1.name
            this.selectedRegion = region
            console.log('✅ 역지오코딩 성공 - 현재 지역:', region, '주소:', address)
          } else {
            console.warn('⚠️ 역지오코딩 결과 없음')
            this.currentLocationAddress = `위도: ${lat.toFixed(4)}, 경도: ${lng.toFixed(4)}`
          }
        })
      } catch (error) {
        console.error('❌ 역지오코딩 호출 오류:', error)
        this.currentLocationAddress = `위도: ${lat.toFixed(4)}, 경도: ${lng.toFixed(4)}`
      }
    },
    
    useCurrentLocation() {
      if (this.currentLocation) {
        console.log('현재 위치 사용 버튼 클릭 - 저장된 위치:', this.currentLocation)
        
        // 지도 중심 이동
        this.map.setCenter(new window.naver.maps.LatLng(this.currentLocation.lat, this.currentLocation.lng))
        this.map.setZoom(14)
        
        // 역지오코딩을 다시 호출하여 지역 선택 업데이트
        this.getAddressFromCoords(this.currentLocation.lat, this.currentLocation.lng)
        
        // 운동 종류 초기화 (지역 변경과 동일한 동작)
        this.selectedCategory = ''
        
        // 검색 결과 초기화 (다른 지역의 결과가 표시되어 있을 수 있음)
        this.currentPage = 1
        this.displayedPlaces = []
        this.clearMarkers()
      } else {
        console.log('저장된 위치 없음 - 새로 위치 정보 가져오기')
        this.getCurrentLocation()
      }
    },
    
    autoUseCurrentLocation() {
      // 챗봇에서 "집 근처" 요청 시 자동으로 현재 위치 사용
      console.log('자동 위치 사용 시작')
      this.loadingLocation = true
      
      navigator.geolocation.getCurrentPosition(
        (position) => {
          this.currentLocation = {
            lat: position.coords.latitude,
            lng: position.coords.longitude
          }
          
          console.log('✅ 자동 위치 정보 가져오기 성공:', this.currentLocation)
          
          // 지도 중심 이동
          if (this.map) {
            this.map.setCenter(new window.naver.maps.LatLng(this.currentLocation.lat, this.currentLocation.lng))
            this.map.setZoom(14)
          }
          
          // 주소 가져오기
          this.getAddressFromCoords(this.currentLocation.lat, this.currentLocation.lng)
          
          this.loadingLocation = false
          
          // 선택된 운동 종류가 있으면 자동으로 검색
          if (this.selectedCategory) {
            setTimeout(() => {
              this.searchPlaces()
            }, 500)
          }
        },
        (error) => {
          console.error('❌ 자동 위치 정보 오류:', error)
          this.loadingLocation = false
          
          // 사용자에게 알림
          alert('위치 정보를 가져올 수 없습니다.\n브라우저 설정에서 위치 권한을 허용해주세요.')
        },
        {
          enableHighAccuracy: false,
          timeout: 10000,
          maximumAge: 0
        }
      )
    },
    
    initMap() {
      try {
        // 강남역 중심으로 지도 초기화
        const mapOptions = {
          center: new window.naver.maps.LatLng(37.498, 127.028),
          zoom: 14
        }
        this.map = new window.naver.maps.Map('map', mapOptions)
        console.log('지도 초기화 성공')
      } catch (error) {
        console.error('지도 초기화 실패:', error)
        alert('지도 초기화에 실패했습니다.')
      }
    },
    
    onRegionChange() {
      // 지역이 변경되면 운동 선택 초기화하고 검색
      this.selectedCategory = ''
      this.currentPage = 1
      this.displayedPlaces = []
      // 지역만 선택된 경우 검색하지 않음
    },
    
    async searchPlaces() {
      // 지역과 운동 종류가 모두 선택되었을 때만 검색
      if (!this.selectedRegion || !this.selectedCategory) {
        this.displayedPlaces = []
        this.clearMarkers()
        return
      }
      
      this.currentPage = 1
      this.displayedPlaces = []
      await this.loadPlacesFromNaver()
    },
    
    async loadPlacesFromNaver() {
      if (!this.selectedRegion || !this.selectedCategory) {
        return
      }
      
      this.loadingPlaces = true
      
      try {
        // 검색 쿼리: "지역 + 운동종류"
        const query = `${this.selectedRegion} ${this.selectedCategory}`
        console.log(`네이버 API 검색: ${query}, 페이지: ${this.currentPage}`)
        
        const response = await api.searchPlacesFromNaver(query, this.currentPage)
        const newPlaces = response.data
        
        // 기존 목록에 추가
        this.displayedPlaces = [...this.displayedPlaces, ...newPlaces]
        
        // 더 많은 페이지가 있는지 확인 (10개 미만이면 마지막 페이지)
        this.hasMorePages = newPlaces.length === 10
        
        console.log(`장소 ${newPlaces.length}개 로드됨, 총 ${this.displayedPlaces.length}개`)
        
        // 마커 표시
        this.displayMarkers()
        
      } catch (error) {
        console.error('네이버 장소 검색 실패:', error)
        alert('장소 정보를 불러오는데 실패했습니다. 네이버 API 설정을 확인해주세요.')
      } finally {
        this.loadingPlaces = false
      }
    },
    
    async loadMorePlaces() {
      this.currentPage++
      await this.loadPlacesFromNaver()
    },
    
    clearMarkers() {
      // 기존 마커 제거
      this.markers.forEach(marker => {
        try {
          marker.setMap(null)
        } catch (error) {
          console.error('마커 제거 실패:', error)
        }
      })
      this.markers = []
      this.infoWindows.forEach(infoWindow => {
        try {
          infoWindow.close()
        } catch (error) {
          console.error('정보창 닫기 실패:', error)
        }
      })
      this.infoWindows = []
    },
    
    displayMarkers() {
      // 지도가 초기화되지 않았으면 중단
      if (!this.map) {
        console.error('지도가 초기화되지 않았습니다.')
        return
      }
      
      // 기존 마커 제거
      this.clearMarkers()
      
      // 새 마커 생성 - displayedPlaces만 표시
      this.displayedPlaces.forEach(place => {
        try {
          const position = new window.naver.maps.LatLng(place.latitude, place.longitude)
          
          const marker = new window.naver.maps.Marker({
            position: position,
            map: this.map,
            title: place.name
          })
        
          // 정보창 생성
          const contentString = `
            <div style="padding:10px; min-width:200px;">
              <h6>${place.name}</h6>
              <p style="margin:5px 0;">
                <span class="badge bg-primary">${place.category}</span><br>
                <small>${place.address}</small><br>
                ${place.description ? `<small>${place.description}</small><br>` : ''}
                <small><strong>운영시간:</strong> ${place.operatingHours}</small>
                ${place.phone ? `<br><small><strong>전화:</strong> ${place.phone}</small>` : ''}
              </p>
            </div>
          `
          
          const infoWindow = new window.naver.maps.InfoWindow({
            content: contentString
          })
          
          // 마커 클릭 이벤트
          window.naver.maps.Event.addListener(marker, 'click', () => {
            // 다른 정보창 닫기
            this.infoWindows.forEach(iw => iw.close())
            infoWindow.open(this.map, marker)
          })
          
          this.markers.push(marker)
          this.infoWindows.push(infoWindow)
        } catch (error) {
          console.error('마커 생성 실패:', error)
        }
      })
      
      // 마커가 있으면 첫 번째 마커 위치로 지도 이동
      if (this.displayedPlaces.length > 0 && this.map) {
        try {
          const firstPlace = this.displayedPlaces[0]
          this.map.setCenter(new window.naver.maps.LatLng(firstPlace.latitude, firstPlace.longitude))
        } catch (error) {
          console.error('지도 중심 이동 실패:', error)
        }
      }
    },
    
    focusPlace(place) {
      if (!this.map) {
        console.error('지도가 초기화되지 않았습니다.')
        return
      }
      
      try {
        const position = new window.naver.maps.LatLng(place.latitude, place.longitude)
        this.map.setCenter(position)
        this.map.setZoom(16)
        
        // 해당 마커의 정보창 열기
        const markerIndex = this.displayedPlaces.findIndex(p => 
          (p.id && p.id === place.id) || (p.name === place.name && p.address === place.address)
        )
        if (markerIndex >= 0) {
          this.infoWindows.forEach(iw => iw.close())
          this.infoWindows[markerIndex].open(this.map, this.markers[markerIndex])
        }
      } catch (error) {
        console.error('장소 포커스 실패:', error)
      }
    }
  }
}
</script>

<style scoped>
.map-page-container {
  max-width: 1200px;
}

.text-main {
  color: var(--text-main);
}

.text-sub {
  color: var(--text-sub);
}

.bg-primary-light {
  background-color: var(--primary-light) !important;
}

.custom-input-group {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: inset 0 0 0 1px #eee;
}

.custom-input-group:focus-within {
  box-shadow: inset 0 0 0 1px var(--primary-color);
}

.filter-card {
  border-radius: 20px;
  background: #fff;
}

.map-wrapper {
  border-radius: 20px;
  overflow: hidden;
  border: 4px solid #fff;
}

.map-overlay-badge {
  position: absolute;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 100;
}

.place-card {
  background: #fff;
  border-radius: 20px;
  border: 1px solid transparent;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: all 0.3s ease;
}

.place-card:hover {
  transform: translateY(-5px);
  box-shadow: var(--shadow-md);
  border-color: var(--primary-light);
}

.text-truncate-2 {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* Spinner Color Override */
.spinner-border.text-primary {
  color: var(--primary-color) !important;
}
</style>
