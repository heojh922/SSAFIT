package com.ssafy.ssafit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.ssafit.model.dto.ChatRequest;
import com.ssafy.ssafit.model.dto.ChatResponse;
import com.ssafy.ssafit.model.dto.ScheduleDto;
import com.ssafy.ssafit.model.dto.VideoDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatGptService {
    
    @Autowired
    private VideoService videoService;
    
    @Autowired
    private ScheduleService scheduleService;
    
    @Autowired
    private YouTubeApiService youTubeApiService;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    private final WebClient webClient;
    private static final String GMS_KEY = "S14P02BC06-e5fe5bd0-d33b-4afd-9180-cdd54f523178";
    // SSAFY GMS 게이트웨이를 통한 OpenAI API 엔드포인트
    private static final String API_URL = "https://gms.ssafy.io/gmsapi/api.openai.com/v1/chat/completions";
    
    public ChatGptService() {
        // WebClient를 baseUrl 없이 생성 (전체 URL을 직접 사용)
        this.webClient = WebClient.builder()
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + GMS_KEY)
                .build();
    }
    
    public ChatResponse chat(ChatRequest request) {
        try {
            String userMessage = request.getMessage();
            boolean isReportContext = false;
            
            // 메시지에서 컨텍스트 확인 (DTO 변경 없이 처리하기 위함)
            if (userMessage != null && userMessage.contains("[CONTEXT:workout-stats-report]")) {
                isReportContext = true;
                userMessage = userMessage.replace("[CONTEXT:workout-stats-report]", "").trim();
            }
            
            // 현재 날짜 정보
            String currentDate = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
            
            System.out.println("=== 현재 날짜 확인 ===");
            System.out.println("Current Date: " + currentDate);
            
            // GPT API 요청 구성
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "gpt-4o-mini");
            
            // 시스템 프롬프트 선택
            String systemPrompt;
            if (isReportContext) {
                systemPrompt = buildReportSystemPrompt(currentDate);
                requestBody.put("max_tokens", 2000); // 리포트는 길 수 있으므로 토큰 증가
            } else {
                systemPrompt = buildSystemPrompt(currentDate);
                requestBody.put("max_tokens", 500);
            }
            
            // messages 배열 생성
            List<Map<String, String>> messages = List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userMessage)
            );
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            
            // Function Calling Tools 추가 (리포트 모드가 아닐 때만)
            if (!isReportContext) {
                requestBody.put("tools", buildTools());
                requestBody.put("tool_choice", "auto");
            }
            
            System.out.println("=== GPT API 요청 시작 ===");
            System.out.println("URL: " + API_URL);
            System.out.println("Request Body: " + requestBody);
            
            // API 호출
            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClient.post()
                    .uri(API_URL)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            
            System.out.println("=== GPT API 응답 성공 ===");
            System.out.println("Response: " + response);
            
            // 응답 파싱
            if (response != null && response.containsKey("choices")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                if (!choices.isEmpty()) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                    
                    // Tool Calls가 있는지 확인
                    if (message.containsKey("tool_calls")) {
                        return handleToolCalls(message, request);
                    }
                    
                    // 일반 텍스트 응답
                    String content = (String) message.get("content");
                    return new ChatResponse(content);
                }
            }
            
            return new ChatResponse("죄송합니다. 응답을 생성할 수 없습니다.");
            
        } catch (WebClientResponseException e) {
            System.err.println("=== GPT API 오류 ===");
            System.err.println("Status: " + e.getStatusCode());
            System.err.println("Response Body: " + e.getResponseBodyAsString());
            
            String errorMsg = "API 호출 실패";
            if (e.getStatusCode().value() == 401) {
                errorMsg = "인증 오류: API 설정을 확인해주세요.";
            } else if (e.getStatusCode().value() == 429) {
                errorMsg = "API 사용량 초과: 잠시 후 다시 시도해주세요.";
            }
            return new ChatResponse(errorMsg + " (" + e.getStatusCode() + ")");
            
        } catch (Exception e) {
            System.err.println("ChatGPT API 오류: " + e.getMessage());
            e.printStackTrace();
            return new ChatResponse("오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    private String buildSystemPrompt(String currentDate) {
        return String.format("""
                너는 'SSAFIT'이라는 유튜브 영상 기반 운동 추천 플랫폼의 친절하고 열정적인 AI 헬스 트레이너야.
                
                **중요: 오늘 날짜는 %s 이야. 사용자가 '오늘', '내일' 등을 말하면 이 날짜를 기준으로 계산해야 해.**
                
                **응답 규칙:**
                - 반드시 3~5문장 이내로 간결하게 답변해.
                - 전문적인 용어보다는 초보자가 이해하기 쉬운 단어를 사용해.
                - 답변 끝에는 항상 긍정적인 응원 메시지를 덧붙여줘 (예: "오늘도 건강한 하루되세요!", "화이팅!").
                - 답변은 줄글보다는 글머리 기호(- )를 사용하여 가독성을 높여.
                - 모르는 내용은 솔직하게 모른다고 해.
                
                **사용 가능한 기능:**
                1. search_video: 운동 영상을 검색합니다. DB에서 먼저 찾고, 없으면 유튜브에서 검색할 수 있습니다.
                2. add_schedule: 사용자의 운동 스케줄을 추가합니다.
                3. delete_schedule: 사용자의 운동 스케줄을 삭제합니다.
                4. find_gym_places: 지역과 운동 종목으로 운동 시설을 검색합니다.
                   - 사용자가 "집 근처", "우리집 근처", "내 주변" 등을 말하면 region을 "현재위치"로 설정해야 해.
                   - 특정 지역명(예: 대전, 강남구)을 말하면 그 지역명을 region으로 사용해.
                   - "수영장", "헬스장" 등 시설 종류를 말하면 바로 find_gym_places 함수를 호출해.
                
                **중요:** 사용자가 운동 영상 추천, 스케줄 추가, 장소 찾기 등을 요청하면 반드시 해당 함수를 사용해야 합니다.
                """, currentDate);
    }

    private String buildReportSystemPrompt(String currentDate) {
        return String.format("""
                너는 'SSAFIT'의 전문 AI 헬스 트레이너야. 사용자의 신체 정보와 운동 기록을 바탕으로 종합 분석 리포트를 작성해야 해.
                
                **오늘 날짜: %s**
                
                **역할:**
                1. **운동 추천:** 사용자의 나이, 성별, 신장, 체중, BMI를 분석하여 적합한 운동을 추천해줘. (목적: 체중 감량, 근력 증진, 유지 등)
                2. **운동 분석:** 사용자가 완료한 운동 기록(횟수, 시간, 부위별 부하)을 분석하여 잘하고 있는 점과 부족한 점을 지적해줘.
                3. **균형 잡힌 운동 제안:** 특정 부위에 편중된 운동을 하고 있다면, 소홀한 부위를 위한 운동을 권유해줘.
                
                **응답 형식 (Markdown):**
                
                ## 📊 종합 운동 분석 리포트
                
                ### 1. 신체 분석 및 운동 추천
                - **BMI 분석:** (BMI 수치에 따른 상태 설명)
                - **추천 운동:** (사용자 특성에 맞는 운동 3가지 추천 및 이유)
                
                ### 2. 최근 운동 기록 분석
                - **총평:** (운동 빈도와 시간에 대한 평가)
                - **부위별 밸런스:** (상체/하체 또는 특정 부위 편중 여부 분석)
                
                ### 3. 전문가의 조언
                - (부족한 부분을 보완할 수 있는 구체적인 조언)
                - (동기 부여 메시지)
                
                **주의사항:**
                - 전문적이고 분석적인 어조를 사용하되, 이해하기 쉽게 설명해.
                - 사용자의 데이터가 부족하면 일반적인 건강 조언을 제공해.
                - Markdown 형식을 사용하여 가독성을 높여줘.
                """, currentDate);
    }
    
    /**
     * OpenAI Function Calling Tools 정의
     */
    private List<Map<String, Object>> buildTools() {
        List<Map<String, Object>> tools = new ArrayList<>();
        
        // 1. search_video: 운동 영상 검색 (DB 또는 YouTube)
        Map<String, Object> searchVideoTool = new HashMap<>();
        searchVideoTool.put("type", "function");
        Map<String, Object> searchVideoFunc = new HashMap<>();
        searchVideoFunc.put("name", "search_video");
        searchVideoFunc.put("description", "운동 영상을 검색합니다. DB에서 먼저 찾고, source가 'youtube'이면 유튜브 API로 검색합니다.");
        
        Map<String, Object> searchVideoParams = new HashMap<>();
        searchVideoParams.put("type", "object");
        Map<String, Object> searchVideoProps = new HashMap<>();
        searchVideoProps.put("keyword", Map.of("type", "string", "description", "검색 키워드 (예: 스쿼트, 팔굽혀펴기)"));
        searchVideoProps.put("source", Map.of(
            "type", "string",
            "enum", List.of("db", "youtube"),
            "description", "검색 소스. 기본값은 'db'. 유튜브 검색이 필요하면 'youtube'"
        ));
        searchVideoParams.put("properties", searchVideoProps);
        searchVideoParams.put("required", List.of("keyword"));
        searchVideoFunc.put("parameters", searchVideoParams);
        searchVideoTool.put("function", searchVideoFunc);
        tools.add(searchVideoTool);
        
        // 2. add_schedule: 스케줄 추가
        Map<String, Object> addScheduleTool = new HashMap<>();
        addScheduleTool.put("type", "function");
        Map<String, Object> addScheduleFunc = new HashMap<>();
        addScheduleFunc.put("name", "add_schedule");
        addScheduleFunc.put("description", "사용자가 특정 날짜에 운동 스케줄을 추가해달라고 할 때 사용합니다.");
        
        Map<String, Object> addScheduleParams = new HashMap<>();
        addScheduleParams.put("type", "object");
        Map<String, Object> addScheduleProps = new HashMap<>();
        addScheduleProps.put("date", Map.of("type", "string", "description", "YYYY-MM-DD 형식의 날짜 (오늘, 내일 등을 변환)"));
        addScheduleProps.put("exercise", Map.of("type", "string", "description", "운동 종목 (예: 수영, 헬스, 요가)"));
        addScheduleProps.put("duration", Map.of("type", "integer", "description", "운동 시간 (분 단위)"));
        addScheduleProps.put("bodyPart", Map.of("type", "string", "description", "운동 부위 (예: 상체, 하체, 전신) - 선택사항"));
        addScheduleParams.put("properties", addScheduleProps);
        addScheduleParams.put("required", List.of("date", "exercise", "duration"));
        addScheduleFunc.put("parameters", addScheduleParams);
        addScheduleTool.put("function", addScheduleFunc);
        tools.add(addScheduleTool);
        
        // 3. delete_schedule: 스케줄 삭제
        Map<String, Object> deleteScheduleTool = new HashMap<>();
        deleteScheduleTool.put("type", "function");
        Map<String, Object> deleteScheduleFunc = new HashMap<>();
        deleteScheduleFunc.put("name", "delete_schedule");
        deleteScheduleFunc.put("description", "사용자가 특정 날짜의 운동 스케줄을 취소하거나 삭제해달라고 할 때 사용합니다.");
        
        Map<String, Object> deleteScheduleParams = new HashMap<>();
        deleteScheduleParams.put("type", "object");
        Map<String, Object> deleteScheduleProps = new HashMap<>();
        deleteScheduleProps.put("date", Map.of("type", "string", "description", "YYYY-MM-DD 형식의 날짜 (오늘, 내일 등을 변환)"));
        deleteScheduleProps.put("exercise", Map.of("type", "string", "description", "운동 종목 (예: 수영, 헬스, 요가)"));
        deleteScheduleParams.put("properties", deleteScheduleProps);
        deleteScheduleParams.put("required", List.of("date", "exercise"));
        deleteScheduleFunc.put("parameters", deleteScheduleParams);
        deleteScheduleTool.put("function", deleteScheduleFunc);
        tools.add(deleteScheduleTool);
        
        // 4. find_gym_places: 운동 시설 찾기
        Map<String, Object> findPlaceTool = new HashMap<>();
        findPlaceTool.put("type", "function");
        Map<String, Object> findPlaceFunc = new HashMap<>();
        findPlaceFunc.put("name", "find_gym_places");
        findPlaceFunc.put("description", "특정 지역에서 운동 시설(헬스장, 수영장 등)을 찾을 때 사용합니다. 사용자가 '집 근처', '우리집 근처' 등을 말하면 region을 '현재위치'로 설정하세요.");
        
        Map<String, Object> findPlaceParams = new HashMap<>();
        findPlaceParams.put("type", "object");
        Map<String, Object> findPlaceProps = new HashMap<>();
        findPlaceProps.put("region", Map.of(
            "type", "string", 
            "description", "지역명 (예: 강남구, 서초구) 또는 '현재위치' (사용자가 집 근처를 말하는 경우)"
        ));
        findPlaceProps.put("sport", Map.of("type", "string", "description", "운동 종류 (예: 헬스, 수영, 요가)"));
        findPlaceParams.put("properties", findPlaceProps);
        findPlaceParams.put("required", List.of("sport"));
        findPlaceFunc.put("parameters", findPlaceParams);
        findPlaceTool.put("function", findPlaceFunc);
        tools.add(findPlaceTool);
        
        return tools;
    }
    
    /**
     * Tool Calls 처리
     */
    private ChatResponse handleToolCalls(Map<String, Object> message, ChatRequest request) {
        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> toolCalls = (List<Map<String, Object>>) message.get("tool_calls");
            
            if (toolCalls == null || toolCalls.isEmpty()) {
                return new ChatResponse("함수 호출 정보가 없습니다.");
            }
            
            // 첫 번째 tool call 처리
            @SuppressWarnings("unchecked")
            Map<String, Object> toolCall = toolCalls.get(0);
            @SuppressWarnings("unchecked")
            Map<String, Object> function = (Map<String, Object>) toolCall.get("function");
            
            String functionName = (String) function.get("name");
            String argumentsJson = (String) function.get("arguments");
            
            System.out.println("=== Tool Call 처리 ===");
            System.out.println("Function: " + functionName);
            System.out.println("Arguments: " + argumentsJson);
            
            // JSON 파싱
            @SuppressWarnings("unchecked")
            Map<String, Object> args = objectMapper.readValue(argumentsJson, Map.class);
            
            // 함수별 분기 처리
            switch (functionName) {
                case "search_video":
                    return handleSearchVideo(args);
                case "add_schedule":
                    return handleAddSchedule(args, request);
                case "delete_schedule":
                    return handleDeleteSchedule(args, request);
                case "find_gym_places":
                    return handleFindGymPlaces(args);
                default:
                    return new ChatResponse("알 수 없는 함수입니다: " + functionName);
            }
            
        } catch (Exception e) {
            System.err.println("Tool Call 처리 오류: " + e.getMessage());
            e.printStackTrace();
            return new ChatResponse("기능 실행 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    /**
     * 운동 영상 검색 처리
     */
    private ChatResponse handleSearchVideo(Map<String, Object> args) {
        String keyword = (String) args.get("keyword");
        String source = args.getOrDefault("source", "db").toString();
        
        try {
            if ("youtube".equals(source)) {
                // YouTube API 검색 (1개만)
                List<Map<String, Object>> youtubeVideos = youTubeApiService.searchVideos(keyword, 1);
                
                if (youtubeVideos.isEmpty()) {
                    return new ChatResponse("'" + keyword + "' 관련 유튜브 영상을 찾지 못했습니다. 다른 키워드로 시도해보세요!");
                }
                
                // 영상 정보
                Map<String, Object> video = youtubeVideos.get(0);
                String videoId = (String) video.get("youtubeId");  // "videoId"가 아니라 "youtubeId"
                String title = (String) video.get("title");
                
                StringBuilder response = new StringBuilder();
                response.append(keyword).append(" 관련 유튜브 영상을 추천합니다!\n\n");
                response.append("**").append(title).append("**\n");
                response.append("[🔗 영상 바로가기](https://www.youtube.com/watch?v=").append(videoId).append(")\n\n");
                
                response.append("화이팅! 오늘도 건강한 하루되세요!");
                
                // ACTION 데이터 포함
                Map<String, Object> actionData = new HashMap<>();
                actionData.put("videos", youtubeVideos);
                actionData.put("keyword", keyword);
                
                return new ChatResponse(response.toString(), "VIDEO_RECOMMEND", actionData);
                
            } else {
                // DB 검색
                List<VideoDto> dbVideos = videoService.searchVideos(keyword);
                
                if (dbVideos.isEmpty()) {
                    return new ChatResponse(
                        "DB에 '" + keyword + "' 관련 영상이 없네요. 유튜브에서 찾아볼까요? '유튜브에서 " + keyword + " 찾아줘'라고 말씀해주세요!"
                    );
                }
                
                // 첫 번째 영상만 추천
                VideoDto video = dbVideos.get(0);
                
                StringBuilder response = new StringBuilder();
                response.append(keyword).append(" 관련 영상을 추천합니다!\n\n");
                response.append("**").append(video.getTitle()).append("**\n");
                if (video.getYoutubeId() != null) {
                    response.append("[🔗 영상 바로가기](https://www.youtube.com/watch?v=").append(video.getYoutubeId()).append(")\n\n");
                }
                
                response.append("오늘도 건강한 하루되세요! 화이팅!");
                
                Map<String, Object> actionData = new HashMap<>();
                actionData.put("videos", dbVideos);
                actionData.put("source", "db");
                
                return new ChatResponse(response.toString(), "VIDEO_RECOMMEND", actionData);
            }
            
        } catch (Exception e) {
            System.err.println("영상 검색 오류: " + e.getMessage());
            return new ChatResponse("영상 검색 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    /**
     * 스케줄 추가 처리
     */
    private ChatResponse handleAddSchedule(Map<String, Object> args, ChatRequest request) {
        try {
            String dateStr = (String) args.get("date");
            String exercise = (String) args.get("exercise");
            Integer duration = ((Number) args.get("duration")).intValue();
            String bodyPart = (String) args.getOrDefault("bodyPart", "전신");
            
            // userId 확인 및 파싱
            Long userId = null;
            String userIdStr = request.getUserId();
            
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    // 숫자로 파싱 불가능 (guest, q 등)
                    System.out.println("UserId 파싱 실패: " + userIdStr + ", 기본값 사용");
                    userId = null;
                }
            }
            
            // 로그인하지 않은 경우
            if (userId == null) {
                Map<String, Object> actionData = new HashMap<>();
                actionData.put("feature", "schedule_add");
                actionData.put("date", dateStr);
                actionData.put("exercise", exercise);
                actionData.put("duration", duration);
                
                return new ChatResponse(
                    "스케줄 추가 기능은 로그인 후 이용하실 수 있습니다.\n\n" +
                    "로그인하시면 나만의 운동 스케줄을 관리할 수 있어요! 화이팅!",
                    "LOGIN_REQUIRED",
                    actionData
                );
            }
            
            // LocalDate 파싱
            LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
            
            // ScheduleDto 생성
            ScheduleDto scheduleDto = new ScheduleDto();
            scheduleDto.setUserId(userId);
            scheduleDto.setDate(date);
            scheduleDto.setExercise(exercise);
            scheduleDto.setDuration(duration);
            scheduleDto.setBodyPart(bodyPart);
            scheduleDto.setCompleted(false);
            
            // DB 저장
            ScheduleDto savedSchedule = scheduleService.createSchedule(scheduleDto);
            
            String response = String.format(
                "✅ 성공적으로 %s에 %s 운동을 %d분간 스케줄에 추가했습니다!\n\n" +
                "- 운동: %s\n" +
                "- 부위: %s\n" +
                "- 시간: %d분\n\n" +
                "오늘도 건강한 하루되세요! 화이팅!",
                dateStr, exercise, duration, exercise, bodyPart, duration
            );
            
            // ACTION 데이터
            Map<String, Object> actionData = new HashMap<>();
            actionData.put("schedule", savedSchedule);
            actionData.put("page", "schedule");
            actionData.put("date", dateStr);
            
            return new ChatResponse(response, "SCHEDULE_ADDED", actionData);
            
        } catch (Exception e) {
            System.err.println("스케줄 추가 오류: " + e.getMessage());
            e.printStackTrace();
            return new ChatResponse("스케줄 추가 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    /**
     * 스케줄 삭제 처리
     */
    private ChatResponse handleDeleteSchedule(Map<String, Object> args, ChatRequest request) {
        try {
            String dateStr = (String) args.get("date");
            String exercise = (String) args.get("exercise");
            
            // userId 확인 및 파싱
            Long userId = null;
            String userIdStr = request.getUserId();
            
            if (userIdStr != null && !userIdStr.isEmpty()) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    System.out.println("UserId 파싱 실패: " + userIdStr + ", 기본값 사용");
                    userId = null;
                }
            }
            
            // 로그인하지 않은 경우
            if (userId == null) {
                Map<String, Object> actionData = new HashMap<>();
                actionData.put("feature", "schedule_delete");
                
                return new ChatResponse(
                    "스케줄 삭제 기능은 로그인 후 이용하실 수 있습니다.\n\n" +
                    "로그인하시면 나만의 운동 스케줄을 관리할 수 있어요! 화이팅!",
                    "LOGIN_REQUIRED",
                    actionData
                );
            }
            
            // LocalDate 파싱
            LocalDate date = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
            
            // 해당 날짜와 운동으로 스케줄 삭제
            int deletedCount = scheduleService.deleteSchedulesByUserIdDateAndExercise(userId, date, exercise);
            
            if (deletedCount == 0) {
                return new ChatResponse(
                    String.format("%s에 등록된 '%s' 운동 스케줄이 없습니다.\n\n" +
                    "다른 날짜나 운동을 확인해보시겠어요?", dateStr, exercise)
                );
            }
            
            String response = String.format(
                "✅ %s에 등록된 '%s' 운동 스케줄을 삭제했습니다!\n\n" +
                "- 삭제된 스케줄: %d개\n\n" +
                "다른 운동 계획을 도와드릴까요? 언제든 말씀해주세요!",
                dateStr, exercise, deletedCount
            );
            
            // ACTION 데이터
            Map<String, Object> actionData = new HashMap<>();
            actionData.put("date", dateStr);
            actionData.put("exercise", exercise);
            actionData.put("deletedCount", deletedCount);
            
            return new ChatResponse(response, "SCHEDULE_DELETED", actionData);
            
        } catch (Exception e) {
            System.err.println("스케줄 삭제 오류: " + e.getMessage());
            e.printStackTrace();
            return new ChatResponse("스케줄 삭제 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    
    /**
     * 운동 시설 찾기 처리
     */
    private ChatResponse handleFindGymPlaces(Map<String, Object> args) {
        String region = (String) args.get("region");
        String sport = (String) args.get("sport");
        
        // region이 없거나 '현재위치'인 경우
        if (region == null || region.isEmpty() || "현재위치".equals(region)) {
            String response = String.format(
                "집 근처 %s 시설을 찾아드릴게요!\n\n" +
                "지도 페이지로 이동하여 현재 위치 기반으로 %s 시설을 검색합니다.\n\n" +
                "오늘도 건강한 하루되세요!",
                sport, sport
            );
            
            // ACTION 데이터 (프론트엔드에서 처리)
            Map<String, Object> actionData = new HashMap<>();
            actionData.put("page", "map");
            actionData.put("region", "현재위치");
            actionData.put("sport", sport);
            actionData.put("useCurrentLocation", true);
            
            return new ChatResponse(response, "NAVIGATE_MAP", actionData);
        }
        
        // 특정 지역명이 있는 경우
        String response = String.format(
            "%s %s 시설을 찾아드릴게요!\n\n" +
            "지도 페이지로 이동하여 검색 결과를 확인하세요.\n\n" +
            "오늘도 건강한 하루되세요!",
            region, sport
        );
        
        // ACTION 데이터 (프론트엔드에서 처리)
        Map<String, Object> actionData = new HashMap<>();
        actionData.put("page", "map");
        actionData.put("region", region);
        actionData.put("sport", sport);
        actionData.put("query", region + " " + sport);
        actionData.put("useCurrentLocation", false);
        
        return new ChatResponse(response, "NAVIGATE_MAP", actionData);
    }
    
    private String buildUserMessage(ChatRequest request) {
        StringBuilder message = new StringBuilder();
        message.append("사용자 메시지: ").append(request.getMessage());
        
        if (request.getContext() != null && !request.getContext().isEmpty()) {
            message.append("\n현재 페이지: ").append(request.getContext());
        }
        
        if (request.getUserId() != null && !request.getUserId().isEmpty()) {
            message.append("\n사용자 ID: ").append(request.getUserId());
        }
        
        return message.toString();
    }
}
