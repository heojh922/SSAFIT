package com.ssafy.ssafit.model.repository;

import com.ssafy.ssafit.model.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByCategoryOrderByCreatedAtDesc(String category);
    List<Post> findAllByOrderByCreatedAtDesc();
    List<Post> findAllByOrderByIdAsc();
    List<Post> findByCategoryOrderByIdAsc(String category);
}
