package com.ssafy.ssafit.model.dto;

public class VideoDto {
    private Long id;
    private String youtubeId;
    private String title;
    private String description;
    private String channelName;
    private String thumbnailUrl;
    private String part;
    private String exercise;
    private Integer duration;
    private Integer viewCount;
    private Integer likeCount;
    private Integer dislikeCount;
    private Long userId;
    
    public VideoDto() {}
    
    public VideoDto(Long id, String youtubeId, String title, String description, String channelName, 
                   String thumbnailUrl, String part, String exercise, Integer duration, Integer viewCount, Integer likeCount, Integer dislikeCount, Long userId) {
        this.id = id;
        this.youtubeId = youtubeId;
        this.title = title;
        this.description = description;
        this.channelName = channelName;
        this.thumbnailUrl = thumbnailUrl;
        this.part = part;
        this.exercise = exercise;
        this.duration = duration;
        this.viewCount = viewCount;
        this.likeCount = likeCount;
        this.dislikeCount = dislikeCount;
        this.userId = userId;
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getYoutubeId() { return youtubeId; }
    public void setYoutubeId(String youtubeId) { this.youtubeId = youtubeId; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getChannelName() { return channelName; }
    public void setChannelName(String channelName) { this.channelName = channelName; }
    
    public String getThumbnailUrl() { return thumbnailUrl; }
    public void setThumbnailUrl(String thumbnailUrl) { this.thumbnailUrl = thumbnailUrl; }
    
    public String getPart() { return part; }
    public void setPart(String part) { this.part = part; }
    
    public String getExercise() { return exercise; }
    public void setExercise(String exercise) { this.exercise = exercise; }
    
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    
    public Integer getLikeCount() { return likeCount; }

    public Integer getDislikeCount() { return dislikeCount; }
    public void setDislikeCount(Integer dislikeCount) { this.dislikeCount = dislikeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}
