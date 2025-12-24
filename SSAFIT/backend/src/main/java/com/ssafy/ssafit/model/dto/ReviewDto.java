package com.ssafy.ssafit.model.dto;

import java.util.ArrayList;
import java.util.List;

public class ReviewDto {
    private Long id;
    private Long videoId;
    private Long userId;
    private String username;
    private String nickname;
    private Integer rating;
    private String title;
    private String content;
    private Long parentId;
    private String parentNickname;
    private List<ReviewDto> children = new ArrayList<>();
    
    public ReviewDto() {}
    
    public ReviewDto(Long id, Long videoId, Long userId, String username, String nickname, Integer rating, String title, String content, Long parentId, String parentNickname) {
        this.id = id;
        this.videoId = videoId;
        this.userId = userId;
        this.username = username;
        this.nickname = nickname;
        this.rating = rating;
        this.title = title;
        this.content = content;
        this.parentId = parentId;
        this.parentNickname = parentNickname;
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Long getVideoId() { return videoId; }
    public void setVideoId(Long videoId) { this.videoId = videoId; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }

    public String getParentNickname() { return parentNickname; }
    public void setParentNickname(String parentNickname) { this.parentNickname = parentNickname; }

    public List<ReviewDto> getChildren() { return children; }
    public void setChildren(List<ReviewDto> children) { this.children = children; }
}
