package com.ssafy.ssafit.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.ssafit.model.entity.Post;
import com.ssafy.ssafit.model.entity.User;
import com.ssafy.ssafit.model.entity.Video;
import com.ssafy.ssafit.model.repository.PostRepository;
import com.ssafy.ssafit.model.repository.ReviewRepository;
import com.ssafy.ssafit.model.repository.UserRepository;
import com.ssafy.ssafit.model.repository.VideoRepository;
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
    CommandLineRunner initDatabase(UserRepository userRepository, VideoRepository videoRepository, ReviewRepository reviewRepository, PostRepository postRepository, JdbcTemplate jdbcTemplate) {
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
            
            // 비디오 데이터 초기화 (데이터가 없을 때만 실행)
            long existingCount = videoRepository.count();
            if (existingCount == 0) {
                ObjectMapper mapper = new ObjectMapper();
                int totalCount = 0;
                
                // youtube.json 파일 로드 (모든 영상 데이터 통합)
                try {
                    TypeReference<List<Map<String, Object>>> mapTypeReference = new TypeReference<List<Map<String, Object>>>() {};
                    InputStream youtubeStream = new ClassPathResource("youtube.json").getInputStream();
                    List<Map<String, Object>> youtubeVideos = mapper.readValue(youtubeStream, mapTypeReference);
                    
                    // Map 형식을 Video Entity로 변환
                    List<Video> convertedVideos = youtubeVideos.stream().map(map -> {
                        Video video = new Video();
                        video.setYoutubeId((String) map.get("youtubeId"));
                        video.setTitle((String) map.get("title"));
                        video.setDescription((String) map.get("description"));
                        video.setChannelName((String) map.get("channelName"));
                        video.setThumbnailUrl((String) map.get("thumbnailUrl"));
                        video.setPart("전체"); // 기본값 설정
                        return video;
                    }).collect(Collectors.toList());
                    
                    videoRepository.saveAll(convertedVideos);
                    totalCount = convertedVideos.size();
                    System.out.println("✅ youtube.json에서 " + convertedVideos.size() + "개 영상 로드 완료");
                } catch (IOException e) {
                    System.out.println("⚠️ youtube.json 로드 실패: " + e.getMessage());
                }
                
                System.out.println("✅ 총 " + totalCount + "개의 초기 영상 데이터가 DB에 저장되었습니다.");
            } else {
                System.out.println("ℹ️ 기존 영상 데이터 " + existingCount + "개가 존재하여 초기화를 건너뜁니다.");
            }

            // 커뮤니티 더미 데이터 생성 (게시글이 없을 때만 생성)
            if (postRepository.count() == 0) {
                System.out.println("ℹ️ 게시글 데이터가 없어 더미 데이터를 생성합니다.");
                
                // 기존 더미 유저 정리 (user_로 시작하는 임시 계정들 삭제)
                // 주의: 실제 사용자가 user_로 시작하는 아이디를 만들었다면 삭제될 수 있으므로, 
                // 더미 데이터 생성 시에만 사용하는 특수 패턴을 사용하는 것이 좋습니다.
                // 여기서는 기존에 생성된 user_ + nanoTime 패턴의 유저들을 정리합니다.
                List<User> dummyUsers = userRepository.findAll().stream()
                    .filter(u -> u.getUsername().startsWith("user_"))
                    .collect(Collectors.toList());
                
                if (!dummyUsers.isEmpty()) {
                    userRepository.deleteAll(dummyUsers);
                    System.out.println("🗑️ 기존 더미 유저 " + dummyUsers.size() + "명을 정리했습니다.");
                }

                String[] categories = {"헬스", "요가", "수영", "축구", "필라테스", "농구", "태권도"};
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
                List<Post> allPosts = new ArrayList<>();
                int nameIndex = 0;
                
                for (String category : categories) {
                    for (int i = 1; i <= 10; i++) {
                        // 지정된 닉네임 사용
                        String nickname = userNames[nameIndex++];
                        
                        // 유저 생성 (고정된 username 사용으로 중복 생성 방지)
                        // username: dummy_user_0 ~ dummy_user_69
                        String username = "dummy_user_" + (nameIndex - 1);
                        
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
                        
                        allPosts.add(post);
                    }
                }
            
            // 날짜순(오름차순) 정렬: 과거 -> 현재
            allPosts.sort(Comparator.comparing(Post::getCreatedAt));
            
                // 정렬된 순서대로 저장 (ID가 1부터 순차적으로 부여됨)
                postRepository.saveAll(allPosts);
                
                System.out.println("✅ 커뮤니티 더미 데이터 생성 완료 (날짜순 정렬, 총 " + allPosts.size() + "개)");
            } else {
                System.out.println("ℹ️ 기존 게시글 데이터 " + postRepository.count() + "개가 존재하여 초기화를 건너뜁니다.");
            }
        };
    }
}
