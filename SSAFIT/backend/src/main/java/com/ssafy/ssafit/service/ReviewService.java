package com.ssafy.ssafit.service;

import com.ssafy.ssafit.model.dto.ReviewDto;
import com.ssafy.ssafit.model.entity.Review;
import com.ssafy.ssafit.model.entity.User;
import com.ssafy.ssafit.model.entity.Video;
import com.ssafy.ssafit.model.repository.ReviewRepository;
import com.ssafy.ssafit.model.repository.UserRepository;
import com.ssafy.ssafit.model.repository.VideoRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ReviewService {
    
    private final ReviewRepository reviewRepository;
    private final VideoRepository videoRepository;
    private final UserRepository userRepository;
    
    public ReviewService(ReviewRepository reviewRepository, 
                        VideoRepository videoRepository,
                        UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.videoRepository = videoRepository;
        this.userRepository = userRepository;
    }
    
    public List<ReviewDto> getAllReviews() {
        return reviewRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public ReviewDto getReviewById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        return convertToDto(review);
    }
    
    public List<ReviewDto> getReviewsByVideoId(Long videoId) {
        return reviewRepository.findByVideoIdAndParentIsNullOrderByCreatedAtDesc(videoId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public ReviewDto createReview(ReviewDto reviewDto) {
        Video video = videoRepository.findById(reviewDto.getVideoId())
                .orElseThrow(() -> new RuntimeException("Video not found"));
        User user = userRepository.findById(reviewDto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Review review = new Review();
        review.setVideo(video);
        review.setUser(user);
        review.setRating(reviewDto.getRating());
        review.setTitle(reviewDto.getTitle());
        review.setContent(reviewDto.getContent());
        
        if (reviewDto.getParentId() != null) {
            Review parent = reviewRepository.findById(reviewDto.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent review not found"));
            review.setParent(parent);
        }
        
        Review savedReview = reviewRepository.save(review);
        return convertToDto(savedReview);
    }
    
    public ReviewDto updateReview(Long id, ReviewDto reviewDto) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found"));
        review.setRating(reviewDto.getRating());
        review.setTitle(reviewDto.getTitle());
        review.setContent(reviewDto.getContent());
        Review updatedReview = reviewRepository.save(review);
        return convertToDto(updatedReview);
    }
    
    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }
    
    private ReviewDto convertToDto(Review review) {
        ReviewDto dto = new ReviewDto();
        dto.setId(review.getId());
        dto.setVideoId(review.getVideo().getId());
        dto.setUserId(review.getUser().getId());
        dto.setUsername(review.getUser().getUsername());
        dto.setNickname(review.getUser().getNickname());
        dto.setRating(review.getRating());
        dto.setTitle(review.getTitle());
        dto.setContent(review.getContent());
        
        if (review.getParent() != null) {
            dto.setParentId(review.getParent().getId());
            dto.setParentNickname(review.getParent().getUser().getNickname());
        }
        
        if (review.getChildren() != null && !review.getChildren().isEmpty()) {
            dto.setChildren(review.getChildren().stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }
}
