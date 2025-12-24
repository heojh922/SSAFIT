package com.ssafy.ssafit.service;

import com.ssafy.ssafit.model.dto.VideoDto;
import com.ssafy.ssafit.model.entity.Video;
import com.ssafy.ssafit.model.repository.VideoRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class VideoService {
    
    private final VideoRepository videoRepository;
    
    public VideoService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }
    
    public List<VideoDto> getAllVideos() {
        return videoRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public VideoDto getVideoById(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        
        // 조회수 증가
        video.setViewCount(video.getViewCount() + 1);
        
        return convertToDto(video);
    }
    
    public VideoDto createVideo(VideoDto videoDto) {
        Video video = convertToEntity(videoDto);
        Video savedVideo = videoRepository.save(video);
        return convertToDto(savedVideo);
    }
    
    public VideoDto updateVideo(Long id, VideoDto videoDto) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        BeanUtils.copyProperties(videoDto, video, "id", "createdAt", "viewCount", "likeCount", "dislikeCount");
        Video updatedVideo = videoRepository.save(video);
        return convertToDto(updatedVideo);
    }
    
    public void increaseLikeCount(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        video.setLikeCount(video.getLikeCount() + 1);
    }

    public void decreaseLikeCount(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        if (video.getLikeCount() > 0) {
            video.setLikeCount(video.getLikeCount() - 1);
        }
    }
    
    public void increaseDislikeCount(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        video.setDislikeCount(video.getDislikeCount() + 1);
    }

    public void decreaseDislikeCount(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));
        if (video.getDislikeCount() > 0) {
            video.setDislikeCount(video.getDislikeCount() - 1);
        }
    }
    
    public void deleteVideo(Long id) {
        videoRepository.deleteById(id);
    }
    
    public List<VideoDto> getVideosByPart(String part) {
        return videoRepository.findByPart(part).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<VideoDto> searchVideos(String keyword) {
        return videoRepository.findByTitleContaining(keyword).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<VideoDto> getPopularVideos() {
        return videoRepository.findAllByOrderByViewCountDesc().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    private VideoDto convertToDto(Video video) {
        VideoDto dto = new VideoDto();
        BeanUtils.copyProperties(video, dto);
        return dto;
    }
    
    private Video convertToEntity(VideoDto dto) {
        Video video = new Video();
        BeanUtils.copyProperties(dto, video);
        return video;
    }
}
