package com.ssafy.ssafit.controller;

import com.ssafy.ssafit.model.dto.ChatRequest;
import com.ssafy.ssafit.model.dto.ChatResponse;
import com.ssafy.ssafit.service.ChatGptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chatbot")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:8081"}, allowCredentials = "true")
public class ChatGptController {
    
    @Autowired
    private ChatGptService chatGptService;
    
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        try {
            ChatResponse response = chatGptService.chat(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.err.println("ChatBot Controller 오류: " + e.getMessage());
            // 500 에러 대신 200 OK로 에러 메시지를 반환하여 프론트엔드에서 처리하도록 함
            return ResponseEntity.ok(new ChatResponse("오류가 발생했습니다: " + e.getMessage()));
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("ChatBot service is running");
    }
}
