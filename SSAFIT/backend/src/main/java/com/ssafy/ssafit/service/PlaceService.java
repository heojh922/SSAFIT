package com.ssafy.ssafit.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.ssafy.ssafit.model.dto.PlaceDto;
import com.ssafy.ssafit.model.entity.Place;
import com.ssafy.ssafit.model.repository.PlaceRepository;

@Service
@Transactional
public class PlaceService {
    
    private final PlaceRepository placeRepository;
    private final WebClient webClient;
    
    @Value("${naver.search.client.id:}")
    private String naverSearchClientId;
    
    @Value("${naver.search.client.secret:}")
    private String naverSearchClientSecret;
    
    public PlaceService(PlaceRepository placeRepository, WebClient.Builder webClientBuilder) {
        this.placeRepository = placeRepository;
        this.webClient = webClientBuilder.baseUrl("https://openapi.naver.com").build();
    }
    
    public List<PlaceDto> getAllPlaces() {
        return placeRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<PlaceDto> getPlacesByCategory(String category) {
        return placeRepository.findByCategory(category).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public PlaceDto getPlaceById(Long id) {
        Place place = placeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Place not found"));
        return convertToDto(place);
    }
    
    public PlaceDto createPlace(PlaceDto placeDto) {
        Place place = convertToEntity(placeDto);
        Place savedPlace = placeRepository.save(place);
        return convertToDto(savedPlace);
    }
    
    public PlaceDto updatePlace(Long id, PlaceDto placeDto) {
        Place place = placeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Place not found"));
        
        BeanUtils.copyProperties(placeDto, place, "id", "createdAt");
        Place updatedPlace = placeRepository.save(place);
        return convertToDto(updatedPlace);
    }
    
    public void deletePlace(Long id) {
        placeRepository.deleteById(id);
    }
    
    public List<PlaceDto> searchPlaces(String keyword) {
        return placeRepository.findByNameContaining(keyword).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<PlaceDto> searchPlacesFromNaver(String query, int page) {
        try {
            // display는 10개로 고정
            int display = 10;
            int start = (page - 1) * display + 1;
            
            System.out.println("=== 네이버 검색 API 호출 ===");
            System.out.println("검색어: " + query);
            System.out.println("페이지: " + page);
            System.out.println("Search Client ID: " + naverSearchClientId);
            System.out.println("Base URL: https://openapi.naver.com/v1/search/local.json");
            
            String response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1/search/local.json")
                            .queryParam("query", query)
                            .queryParam("display", display)
                            .queryParam("start", start)
                            .build())
                    .header("X-Naver-Client-Id", naverSearchClientId)
                    .header("X-Naver-Client-Secret", naverSearchClientSecret)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            
            System.out.println("API 응답: " + response);
            
            return parseNaverResponse(response);
        } catch (Exception e) {
            System.err.println("=== 네이버 API 호출 실패 ===");
            System.err.println("에러 메시지: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    private List<PlaceDto> parseNaverResponse(String response) {
        List<PlaceDto> places = new ArrayList<>();
        
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            JsonNode root = mapper.readTree(response);
            JsonNode items = root.get("items");
            
            if (items != null && items.isArray()) {
                for (JsonNode item : items) {
                    PlaceDto place = new PlaceDto();
                    
                    // HTML 태그 제거
                    String title = item.get("title").asText().replaceAll("<[^>]*>", "");
                    place.setName(title);
                    
                    String category = item.get("category").asText();
                    // 카테고리에서 마지막 항목만 추출 (예: "음식점>한식>김치찌개" -> "김치찌개")
                    String[] categories = category.split(">");
                    place.setCategory(categories.length > 0 ? categories[categories.length - 1] : category);
                    
                    place.setAddress(item.get("address").asText());
                    place.setDescription(item.get("description").asText().replaceAll("<[^>]*>", ""));
                    
                    // 전화번호
                    if (item.has("telephone") && !item.get("telephone").asText().isEmpty()) {
                        place.setPhone(item.get("telephone").asText());
                    }
                    
                    // 좌표 변환 (네이버는 KATEC 좌표계 사용)
                    if (item.has("mapx") && item.has("mapy")) {
                        int mapx = item.get("mapx").asInt();
                        int mapy = item.get("mapy").asInt();
                        
                        // KATEC을 WGS84(위도/경도)로 변환
                        double[] latLng = convertKATECtoWGS84(mapx, mapy);
                        place.setLatitude(latLng[0]);
                        place.setLongitude(latLng[1]);
                    }
                    
                    // 운영시간은 네이버 API에서 제공하지 않으므로 기본값
                    place.setOperatingHours("정보 없음");
                    
                    places.add(place);
                }
            }
        } catch (Exception e) {
            System.err.println("네이버 응답 파싱 실패: " + e.getMessage());
        }
        
        return places;
    }
    
    private double[] convertKATECtoWGS84(int x, int y) {
        // 네이버 지역검색 API는 KATEC X, Y 좌표를 반환
        // 이를 WGS84 위경도로 변환
        double longitude = x / 10000000.0;
        double latitude = y / 10000000.0;
        
        return new double[]{latitude, longitude};
    }
    
    private PlaceDto convertToDto(Place place) {
        PlaceDto dto = new PlaceDto();
        BeanUtils.copyProperties(place, dto);
        return dto;
    }
    
    private Place convertToEntity(PlaceDto dto) {
        Place place = new Place();
        BeanUtils.copyProperties(dto, place);
        return place;
    }
}
