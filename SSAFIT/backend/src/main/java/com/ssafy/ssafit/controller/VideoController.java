package com.ssafy.ssafit.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.ssafit.model.dto.UserDto;
import com.ssafy.ssafit.model.dto.VideoDto;
import com.ssafy.ssafit.service.VideoService;
import com.ssafy.ssafit.service.YouTubeApiService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/videos")
public class VideoController {
    
    private final VideoService videoService;
    private final YouTubeApiService youTubeApiService;
    
    public VideoController(VideoService videoService, YouTubeApiService youTubeApiService) {
        this.videoService = videoService;
        this.youTubeApiService = youTubeApiService;
    }
    
    @GetMapping
    public ResponseEntity<List<VideoDto>> getAllVideos() {
        return ResponseEntity.ok(videoService.getAllVideos());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<VideoDto> getVideoById(@PathVariable Long id) {
        return ResponseEntity.ok(videoService.getVideoById(id));
    }
    
    @PostMapping
    public ResponseEntity<?> createVideo(@RequestBody VideoDto videoDto, HttpSession session) {
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        
        videoDto.setUserId(loginUser.getId());
        VideoDto created = videoService.createVideo(videoDto);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("video", created);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateVideo(@PathVariable Long id, @RequestBody VideoDto videoDto, HttpSession session) {
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        
        VideoDto existing = videoService.getVideoById(id);
        if (!existing.getUserId().equals(loginUser.getId())) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "수정 권한이 없습니다.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
        
        VideoDto updated = videoService.updateVideo(id, videoDto);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("video", updated);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteVideo(@PathVariable Long id, HttpSession session) {
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        
        VideoDto existing = videoService.getVideoById(id);
        if (!existing.getUserId().equals(loginUser.getId())) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "삭제 권한이 없습니다.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
        }
        
        videoService.deleteVideo(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "영상이 삭제되었습니다.");
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/like")
    public ResponseEntity<?> likeVideo(@PathVariable Long id, HttpSession session) {
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        videoService.increaseLikeCount(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/unlike")
    public ResponseEntity<?> unlikeVideo(@PathVariable Long id, HttpSession session) {
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        videoService.decreaseLikeCount(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/dislike")
    public ResponseEntity<?> dislikeVideo(@PathVariable Long id, HttpSession session) {
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        videoService.increaseDislikeCount(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/undislike")
    public ResponseEntity<?> undislikeVideo(@PathVariable Long id, HttpSession session) {
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        if (loginUser == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "로그인이 필요합니다.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        }
        videoService.decreaseDislikeCount(id);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/part/{part}")
    public ResponseEntity<List<VideoDto>> getVideosByPart(@PathVariable String part) {
        return ResponseEntity.ok(videoService.getVideosByPart(part));
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<VideoDto>> searchVideos(@RequestParam String keyword) {
        return ResponseEntity.ok(videoService.searchVideos(keyword));
    }
    
    @GetMapping("/popular")
    public ResponseEntity<List<VideoDto>> getPopularVideos() {
        return ResponseEntity.ok(videoService.getPopularVideos());
    }
    
    @GetMapping("/youtube/default")
    public ResponseEntity<List<Map<String, Object>>> getDefaultWorkoutVideos() {
        List<Map<String, Object>> videos = youTubeApiService.getDefaultWorkoutVideos();
        return ResponseEntity.ok(videos);
    }
    
    @GetMapping("/youtube/search")
    public ResponseEntity<List<Map<String, Object>>> searchYouTube(@RequestParam String keyword, 
                                                                     @RequestParam(defaultValue = "16") int maxResults) {
        List<Map<String, Object>> results = youTubeApiService.searchVideos(keyword, maxResults);
        return ResponseEntity.ok(results);
    }
    
    @GetMapping("/youtube/details/{videoId}")
    public ResponseEntity<Map<String, Object>> getYouTubeVideoDetails(@PathVariable String videoId) {
        Map<String, Object> details = youTubeApiService.getVideoDetails(videoId);
        return ResponseEntity.ok(details);
    }
}
