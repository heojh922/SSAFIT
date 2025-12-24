package com.ssafy.ssafit.model.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CommentDto {
    private Long id;
    private Long postId;
    private Long userId;
    private String userNickname;
    private String content;
    private LocalDateTime createdAt;
    private Long parentId;
    private String parentNickname;
    private List<CommentDto> children = new ArrayList<>();
    
    public CommentDto() {}
    
    public CommentDto(Long id, Long postId, Long userId, String userNickname, String content, LocalDateTime createdAt, Long parentId, String parentNickname) {
        this.id = id;
        this.postId = postId;
        this.userId = userId;
        this.userNickname = userNickname;
        this.content = content;
        this.createdAt = createdAt;
        this.parentId = parentId;
        this.parentNickname = parentNickname;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getUserNickname() { return userNickname; }
    public void setUserNickname(String userNickname) { this.userNickname = userNickname; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    
    public String getParentNickname() { return parentNickname; }
    public void setParentNickname(String parentNickname) { this.parentNickname = parentNickname; }
    
    public List<CommentDto> getChildren() { return children; }
    public void setChildren(List<CommentDto> children) { this.children = children; }
}
