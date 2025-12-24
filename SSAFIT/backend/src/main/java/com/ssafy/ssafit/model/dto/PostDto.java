package com.ssafy.ssafit.model.dto;

import java.time.LocalDateTime;

public class PostDto {
    private Long id;
    private String title;
    private String content;
    private String category;
    private int viewCount;
    private Long userId;
    private String userNickname;
    private LocalDateTime createdAt;
    private int commentCount;
    
    public PostDto() {}
    
    public PostDto(Long id, String title, String content, String category, int viewCount, Long userId, String userNickname, LocalDateTime createdAt, int commentCount) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.category = category;
        this.viewCount = viewCount;
        this.userId = userId;
        this.userNickname = userNickname;
        this.createdAt = createdAt;
        this.commentCount = commentCount;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public int getViewCount() { return viewCount; }
    public void setViewCount(int viewCount) { this.viewCount = viewCount; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getUserNickname() { return userNickname; }
    public void setUserNickname(String userNickname) { this.userNickname = userNickname; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }
}
