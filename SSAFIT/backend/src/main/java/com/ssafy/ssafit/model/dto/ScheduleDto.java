package com.ssafy.ssafit.model.dto;

import java.time.LocalDate;

public class ScheduleDto {
    private Long id;
    private Long userId;
    private LocalDate date;
    private String exercise;
    private String bodyPart;
    private String detail;
    private Integer duration; // 운동 시간 (분 단위)
    private Boolean completed; // 완료 여부
    
    public ScheduleDto() {}
    
    public ScheduleDto(Long id, Long userId, LocalDate date, String exercise, String bodyPart, String detail, Integer duration, Boolean completed) {
        this.id = id;
        this.userId = userId;
        this.date = date;
        this.exercise = exercise;
        this.bodyPart = bodyPart;
        this.detail = detail;
        this.duration = duration;
        this.completed = completed;
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    
    public String getExercise() { return exercise; }
    public void setExercise(String exercise) { this.exercise = exercise; }
    
    public String getBodyPart() { return bodyPart; }
    public void setBodyPart(String bodyPart) { this.bodyPart = bodyPart; }
    
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    
    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
}
