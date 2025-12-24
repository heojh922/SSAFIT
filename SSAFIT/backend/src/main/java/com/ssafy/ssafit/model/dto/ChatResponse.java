package com.ssafy.ssafit.model.dto;

public class ChatResponse {
    private String response;
    private String action; // navigate, addSchedule, searchPlace 등
    private Object actionData; // 액션 실행에 필요한 데이터
    
    public ChatResponse() {}
    
    public ChatResponse(String response) {
        this.response = response;
    }
    
    public ChatResponse(String response, String action, Object actionData) {
        this.response = response;
        this.action = action;
        this.actionData = actionData;
    }
    
    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }
    
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    
    public Object getActionData() { return actionData; }
    public void setActionData(Object actionData) { this.actionData = actionData; }
}
