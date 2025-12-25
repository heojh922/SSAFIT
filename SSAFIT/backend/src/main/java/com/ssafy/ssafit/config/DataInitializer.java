package com.ssafy.ssafit.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.ssafit.model.entity.Post;
import com.ssafy.ssafit.model.entity.User;
import com.ssafy.ssafit.model.entity.Video;
import com.ssafy.ssafit.model.entity.Place;
import com.ssafy.ssafit.model.repository.PostRepository;
import com.ssafy.ssafit.model.repository.ReviewRepository;
import com.ssafy.ssafit.model.repository.UserRepository;
import com.ssafy.ssafit.model.repository.VideoRepository;
import com.ssafy.ssafit.model.repository.PlaceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import org.springframework.jdbc.core.JdbcTemplate;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

@Configuration
public class DataInitializer {
    
    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, VideoRepository videoRepository, ReviewRepository reviewRepository, PostRepository postRepository, PlaceRepository placeRepository, JdbcTemplate jdbcTemplate) {
        return args -> {
            // Admin 계정 생성
            User admin = null;
            if (!userRepository.existsByUsername("admin")) {
                admin = new User();
                admin.setUsername("admin");
                admin.setPassword("123qwe");
                admin.setEmail("admin@ssafit.com");
                admin.setNickname("관리자");
                admin.setRole("ADMIN");
                admin = userRepository.save(admin);
                System.out.println("✅ 관리자 계정이 생성되었습니다. (아이디: admin, 비밀번호: 123qwe)");
            } else {
                admin = userRepository.findByUsername("admin").orElse(null);
            }
            
            // 장소 데이터는 실시간 Naver MAPS API 및 Naver Search API로 제공
            System.out.println("ℹ️ 장소 데이터는 실시간 API를 통해 제공됩니다.");
            
            // 비디오 데이터 동기화 (youtube.json 기반으로 기본 영상만 업데이트)
            ObjectMapper mapper = new ObjectMapper();
            try {
                TypeReference<List<Map<String, Object>>> mapTypeReference = new TypeReference<List<Map<String, Object>>>() {};
                InputStream youtubeStream = new ClassPathResource("youtube.json").getInputStream();
                List<Map<String, Object>> youtubeVideos = mapper.readValue(youtubeStream, mapTypeReference);
                
                int updatedCount = 0;
                int createdCount = 0;

                for (Map<String, Object> map : youtubeVideos) {
                    String youtubeId = (String) map.get("youtubeId");
                    Video video = videoRepository.findByYoutubeId(youtubeId).orElse(new Video());
                    
                    boolean isNew = video.getId() == null;
                    
                    video.setYoutubeId(youtubeId);
                    video.setTitle((String) map.get("title"));
                    video.setDescription((String) map.get("description"));
                    video.setChannelName((String) map.get("channelName"));
                    video.setThumbnailUrl((String) map.get("thumbnailUrl"));
                    if (video.getPart() == null) {
                        video.setPart("전체");
                    }
                    
                    videoRepository.save(video);
                    
                    if (isNew) createdCount++;
                    else updatedCount++;
                }
                
                System.out.println("✅ 영상 데이터 동기화 완료 (생성: " + createdCount + ", 업데이트: " + updatedCount + ")");
            } catch (IOException e) {
                System.out.println("⚠️ youtube.json 로드 실패: " + e.getMessage());
            }

            // 커뮤니티 더미 데이터 생성 (카테고리별로 확인하여 부족한 경우 생성)
            System.out.println("ℹ️ 커뮤니티 데이터 확인 중...");
            
            String[] categories = {"헬스", "요가", "수영", "축구", "필라테스", "농구", "태권도", "테니스", "탁구", "러닝", "베드민턴"};
            String[] questionTemplates = {
                "할 때 무릎이 아파요",
                "초보인데 조언 부탁드립니다",
                "얼마나 자주 해야 하나요?",
                "장비 추천해주세요",
                "잘하는 꿀팁 있나요?",
                "하고 나면 근육통이 심해요",
                "영상 추천 부탁드려요",
                "같이 하실 분 구합니다",
                "효과 언제부터 나타나나요?",
                "식단은 어떻게 하시나요?"
            };
            
            String[] userNames = {
                "강민경", "강지훈", "고은비", "구본승", "권민재",
                "권혁진", "김나영", "김도윤", "김동현", "김민서",
                "김민수", "김보람", "김성현", "김수진", "김영희",
                "김우진", "김윤아", "김재현", "김지민", "김태희",
                "문지혜", "박서연", "박성진", "박영호", "박재영",
                "박지수", "박진우", "박하준", "박현정", "배준호",
                "백승우", "서유진", "서준영", "성민규", "손민지",
                "송민호", "송지우", "신동욱", "신유나", "신재은",
                "안성민", "안준서", "양지훈", "오세훈", "유재석",
                "윤서준", "윤소예", "이다은", "이동욱", "이민호",
                "이서윤", "이수민", "이승기", "이예린", "이정훈",
                "이준영", "이지은", "이현우", "임수빈", "장민우",
                "장서준", "정다은", "정민수", "정우석", "정은지",
                "조윤서", "조현우", "최지안", "하윤아", "한지수"
            };
            
            Random random = new Random();
            
            // 1. 더미 유저 확보 (없으면 생성)
            List<User> dummyUsers = new ArrayList<>();
            for (int i = 0; i < userNames.length; i++) {
                String username = "dummy_user_" + i;
                String nickname = userNames[i];
                
                User user = userRepository.findByUsername(username).orElse(null);
                if (user == null) {
                    user = new User();
                    user.setUsername(username);
                    user.setPassword("1234");
                    user.setEmail(username + "@example.com");
                    user.setNickname(nickname);
                    user.setRole("USER");
                    user = userRepository.save(user);
                }
                dummyUsers.add(user);
            }
            
            List<Post> newPosts = new ArrayList<>();
            
            // 2. 카테고리별 게시글 확인 및 생성
            for (String category : categories) {
                List<Post> existingPosts = postRepository.findByCategoryOrderByCreatedAtDesc(category);
                
                if (existingPosts.isEmpty()) {
                    System.out.println("ℹ️ '" + category + "' 카테고리 게시글이 없어 생성합니다.");
                    
                    for (int i = 1; i <= 10; i++) {
                        // 랜덤 유저 선택
                        User user = dummyUsers.get(random.nextInt(dummyUsers.size()));
                        
                        // 랜덤 질문 제목 생성
                        String template = questionTemplates[random.nextInt(questionTemplates.length)];
                        String title = category + " " + template;
                        
                        Post post = new Post();
                        post.setTitle(title);
                        post.setContent(category + " 운동을 열심히 하고 싶은데 궁금한 점이 많습니다. " + title + " 답변 부탁드려요!");
                        post.setCategory(category);
                        post.setUser(user);
                        post.setViewCount(random.nextInt(100));
                        
                        // 랜덤 날짜 설정 (최근 30일 이내)
                        LocalDateTime randomDate = LocalDateTime.now()
                            .minusDays(random.nextInt(30))
                            .minusHours(random.nextInt(24))
                            .minusMinutes(random.nextInt(60));
                        post.setCreatedAt(randomDate);
                        
                        newPosts.add(post);
                    }
                }
            }
            
            if (!newPosts.isEmpty()) {
                // 날짜순(오름차순) 정렬
                newPosts.sort(Comparator.comparing(Post::getCreatedAt));
                postRepository.saveAll(newPosts);
                System.out.println("✅ 총 " + newPosts.size() + "개의 새로운 게시글이 생성되었습니다.");
            } else {
                System.out.println("ℹ️ 모든 카테고리에 게시글이 존재합니다.");
            }

            // 장소 더미 데이터 생성 (추가된 운동 종류에 대해서만)
            if (placeRepository.count() == 0) {
                System.out.println("ℹ️ 장소 데이터가 없어 더미 데이터를 생성합니다.");
                
                Random placeRandom = new Random();
                String[] newSports = {"테니스", "탁구", "러닝", "베드민턴"};
                String[][] regions = {
                    {"서울", "37.5665", "126.9780"},
                    {"부산", "35.1796", "129.0756"},
                    {"대구", "35.8714", "128.6014"},
                    {"광주", "35.1595", "126.8526"},
                    {"대전", "36.3504", "127.3845"}
                };
                
                List<Place> allPlaces = new ArrayList<>();
                
                for (String sport : newSports) {
                    for (String[] region : regions) {
                        String cityName = region[0];
                        double baseLat = Double.parseDouble(region[1]);
                        double baseLng = Double.parseDouble(region[2]);
                        
                        Place place = new Place();
                        
                        // 운동별 장소 이름 설정
                        String placeName = "";
                        String description = "";
                        String operatingHours = "평일 06:00-22:00, 주말 08:00-20:00";
                        
                        switch (sport) {
                            case "테니스":
                                placeName = cityName + " 테니스 클럽";
                                description = "실내외 테니스 코트를 갖춘 전문 테니스장입니다. 초보자부터 상급자까지 레슨 가능합니다.";
                                break;
                            case "탁구":
                                placeName = cityName + " 탁구장";
                                description = "최신 시설의 실내 탁구장으로 다양한 레벨의 회원들이 이용 중입니다.";
                                break;
                            case "러닝":
                                placeName = cityName + " 러닝 트랙";
                                description = "전문 러닝 트랙과 샤워 시설을 갖춘 러닝 센터입니다. 러닝 크루도 운영 중입니다.";
                                break;
                            case "베드민턴":
                                placeName = cityName + " 배드민턴장";
                                description = "넓고 쾌적한 실내 배드민턴 코트를 보유하고 있으며, 장비 대여도 가능합니다.";
                                break;
                        }
                        
                        place.setName(placeName);
                        place.setCategory(sport);
                        place.setLatitude(baseLat + (placeRandom.nextDouble() * 0.1 - 0.05)); // ±0.05도 범위로 랜덤화
                        place.setLongitude(baseLng + (placeRandom.nextDouble() * 0.1 - 0.05));
                        place.setAddress(cityName + " " + (char)('가' + placeRandom.nextInt(26)) + "구 " + 
                                       (char)('가' + placeRandom.nextInt(26)) + "동 " + (placeRandom.nextInt(500) + 1) + "-" + 
                                       (placeRandom.nextInt(100) + 1));
                        place.setPhone("02-" + (1000 + placeRandom.nextInt(9000)) + "-" + (1000 + placeRandom.nextInt(9000)));
                        place.setDescription(description);
                        place.setOperatingHours(operatingHours);
                        
                        allPlaces.add(place);
                    }
                }
                
                placeRepository.saveAll(allPlaces);
                System.out.println("✅ 장소 더미 데이터 생성 완료 (총 " + allPlaces.size() + "개)");
            } else {
                System.out.println("ℹ️ 기존 장소 데이터 " + placeRepository.count() + "개가 존재하여 초기화를 건너뜁니다.");
            }
        };
    }
}
