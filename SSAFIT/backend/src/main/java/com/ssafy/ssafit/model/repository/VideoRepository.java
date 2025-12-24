package com.ssafy.ssafit.model.repository;

import com.ssafy.ssafit.model.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
    Optional<Video> findByYoutubeId(String youtubeId);
    List<Video> findByPart(String part);
    List<Video> findByTitleContaining(String title);
    List<Video> findAllByOrderByViewCountDesc();
    List<Video> findAllByOrderByLikeCountDesc();
    List<Video> findAllByOrderByCreatedAtDesc();
}
