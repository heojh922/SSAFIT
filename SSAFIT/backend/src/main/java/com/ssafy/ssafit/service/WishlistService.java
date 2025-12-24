package com.ssafy.ssafit.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.ssafit.model.dto.VideoDto;
import com.ssafy.ssafit.model.entity.Video;
import com.ssafy.ssafit.model.entity.Wishlist;
import com.ssafy.ssafit.model.repository.VideoRepository;
import com.ssafy.ssafit.model.repository.WishlistRepository;

@Service
@Transactional
public class WishlistService {
    
    private final WishlistRepository wishlistRepository;
    private final VideoRepository videoRepository;
    private final VideoService videoService; // To reuse convertToDto if possible, but it's private there.
    // Better to inject VideoRepository and map manually or make convertToDto public/static or use Mapper.
    // For simplicity, I'll just use VideoRepository and map manually or use BeanUtils.
    
    public WishlistService(WishlistRepository wishlistRepository, VideoRepository videoRepository, VideoService videoService) {
        this.wishlistRepository = wishlistRepository;
        this.videoRepository = videoRepository;
        this.videoService = videoService;
    }
    
    public void addWishlist(Long userId, Long videoId) {
        if (wishlistRepository.existsByUserIdAndVideoId(userId, videoId)) {
            return;
        }
        Wishlist wishlist = new Wishlist(userId, videoId);
        wishlistRepository.save(wishlist);
    }
    
    public void removeWishlist(Long userId, Long videoId) {
        wishlistRepository.deleteByUserIdAndVideoId(userId, videoId);
    }
    
    public boolean isWishlisted(Long userId, Long videoId) {
        return wishlistRepository.existsByUserIdAndVideoId(userId, videoId);
    }
    
    public List<VideoDto> getUserWishlist(Long userId) {
        List<Wishlist> wishlists = wishlistRepository.findByUserId(userId);
        List<Long> videoIds = wishlists.stream()
                .map(Wishlist::getVideoId)
                .collect(Collectors.toList());
        
        List<Video> videos = videoRepository.findAllById(videoIds);
        
        // Reuse VideoService logic if possible, but here I'll just map it.
        // Since VideoService.convertToDto is private, I'll just use VideoService.getVideoById in a loop? No, that's N+1.
        // I'll just copy properties.
        return videos.stream()
                .map(video -> {
                    VideoDto dto = new VideoDto();
                    org.springframework.beans.BeanUtils.copyProperties(video, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }
}
