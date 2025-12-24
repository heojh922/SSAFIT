package com.ssafy.ssafit.model.dto;

public class ChatRequest {
    private String message;
    private String userId;
    private String context; // 현재 페이지 컨텍스트 (map, schedule, workout-stats 등)
    
    public ChatRequest() {}
    
    public ChatRequest(String message, String userId, String context) {
        this.message = message;
        this.userId = userId;
        this.context = context;
    }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getContext() { return context; }
    public void setContext(String context) { this.context = context; }
}
