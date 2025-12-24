package com.ssafy.ssafit.service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class YouTubeApiService {
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String CACHE_FILE_PATH = "src/main/resources/youtube.json";
    
    @Value("${youtube.api.key}")
    private String apiKey;
    
    public YouTubeApiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("https://www.googleapis.com/youtube/v3")
                .build();
    }
    
    /**
     * 캐시된 기본 운동 영상을 로드합니다. 없으면 API 호출 후 저장합니다.
     */
    public List<Map<String, Object>> getDefaultWorkoutVideos() {
        File cacheFile = new File(CACHE_FILE_PATH);
        
        // 캐시 파일이 존재하면 로드
        if (cacheFile.exists()) {
            try {
                System.out.println("캐시된 YouTube 데이터 로드 중...");
                List<Map<String, Object>> cachedData = objectMapper.readValue(
                    cacheFile, 
                    objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class)
                );
                System.out.println("캐시된 영상 수: " + cachedData.size());
                return cachedData;
            } catch (IOException e) {
                System.err.println("캐시 파일 읽기 실패: " + e.getMessage());
            }
        }
        
        // 캐시가 없으면 API 호출
        System.out.println("캐시가 없습니다. YouTube API로 데이터 로드 중...");
        List<Map<String, Object>> allVideos = new ArrayList<>();
        String[] categories = {"상체 운동", "하체 운동", "전신 운동", "유산소 운동"};
        
        for (String category : categories) {
            try {
                List<Map<String, Object>> videos = searchVideos(category, 4);
                allVideos.addAll(videos);
            } catch (Exception e) {
                System.err.println(category + " 검색 실패: " + e.getMessage());
            }
        }
        
        // 데이터를 파일로 저장
        if (!allVideos.isEmpty()) {
            try {
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(cacheFile, allVideos);
                System.out.println("YouTube 데이터를 캐시 파일로 저장했습니다: " + allVideos.size() + "개");
            } catch (IOException e) {
                System.err.println("캐시 파일 저장 실패: " + e.getMessage());
            }
        }
        
        return allVideos;
    }
    
    /**
     * YouTube에서 영상을 검색합니다.
     * @param keyword 검색 키워드
     * @param maxResults 최대 결과 수
     * @return 검색된 영상 목록
     */
    public List<Map<String, Object>> searchVideos(String keyword, int maxResults) {
        try {
            System.out.println("========== YouTube API 검색 시작 ==========");
            System.out.println("키워드: " + keyword);
            System.out.println("maxResults: " + maxResults);
            System.out.println("API Key 존재: " + (apiKey != null && !apiKey.isEmpty()));
            
            JsonNode response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("part", "snippet")
                            .queryParam("q", keyword)
                            .queryParam("type", "video")
                            .queryParam("maxResults", maxResults)
                            .queryParam("key", apiKey)
                            .build())
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();
            
            System.out.println("응답 수신: " + (response != null ? "성공" : "null"));
            
            List<Map<String, Object>> results = parseSearchResults(response);
            System.out.println("파싱된 영상 수: " + results.size());
            System.out.println("========== YouTube API 검색 완료 ==========");
            
            return results;
        } catch (Exception e) {
            System.err.println("========== YouTube API 검색 오류 ==========");
            System.err.println("에러 메시지: " + e.getMessage());
            System.err.println("에러 타입: " + e.getClass().getName());
            e.printStackTrace();
            System.err.println("==========================================");
            return new ArrayList<>();
        }
    }
    
    /**
     * 특정 YouTube 영상의 상세 정보를 가져옵니다.
     * @param videoId YouTube 영상 ID
     * @return 영상 상세 정보
     */
    public Map<String, Object> getVideoDetails(String videoId) {
        try {
            JsonNode response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/videos")
                            .queryParam("part", "snippet,contentDetails,statistics")
                            .queryParam("id", videoId)
                            .queryParam("key", apiKey)
                            .build())
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();
            
            if (response != null && response.has("items") && response.get("items").size() > 0) {
                return parseVideoDetails(response.get("items").get(0));
            }
        } catch (Exception e) {
            System.err.println("YouTube API 영상 상세정보 조회 오류: " + e.getMessage());
        }
        return new HashMap<>();
    }
    
    /**
     * 검색 결과를 파싱합니다.
     */
    private List<Map<String, Object>> parseSearchResults(JsonNode response) {
        List<Map<String, Object>> videos = new ArrayList<>();
        
        if (response != null && response.has("items")) {
            for (JsonNode item : response.get("items")) {
                Map<String, Object> video = new HashMap<>();
                
                String videoId = item.get("id").get("videoId").asText();
                JsonNode snippet = item.get("snippet");
                
                video.put("youtubeId", videoId);
                video.put("title", snippet.get("title").asText());
                video.put("description", snippet.get("description").asText());
                video.put("channelName", snippet.get("channelTitle").asText());
                video.put("thumbnailUrl", snippet.get("thumbnails").get("high").get("url").asText());
                video.put("publishedAt", snippet.get("publishedAt").asText());
                
                videos.add(video);
            }
        }
        
        return videos;
    }
    
    /**
     * 영상 상세 정보를 파싱합니다.
     */
    private Map<String, Object> parseVideoDetails(JsonNode item) {
        Map<String, Object> video = new HashMap<>();
        
        String videoId = item.get("id").asText();
        JsonNode snippet = item.get("snippet");
        JsonNode statistics = item.get("statistics");
        
        video.put("youtubeId", videoId);
        video.put("title", snippet.get("title").asText());
        video.put("description", snippet.get("description").asText());
        video.put("channelName", snippet.get("channelTitle").asText());
        video.put("thumbnailUrl", snippet.get("thumbnails").get("high").get("url").asText());
        video.put("publishedAt", snippet.get("publishedAt").asText());
        
        if (statistics != null) {
            video.put("viewCount", statistics.has("viewCount") ? statistics.get("viewCount").asLong() : 0);
            video.put("likeCount", statistics.has("likeCount") ? statistics.get("likeCount").asLong() : 0);
        }
        
        return video;
    }
}
