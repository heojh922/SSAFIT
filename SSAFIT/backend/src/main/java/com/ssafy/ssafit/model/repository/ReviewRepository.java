package com.ssafy.ssafit.model.repository;

import com.ssafy.ssafit.model.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByVideoId(Long videoId);
    List<Review> findByUserId(Long userId);
    List<Review> findByVideoIdOrderByCreatedAtDesc(Long videoId);
    List<Review> findByVideoIdAndParentIsNullOrderByCreatedAtDesc(Long videoId);
}
