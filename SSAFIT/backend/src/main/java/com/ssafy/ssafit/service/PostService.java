package com.ssafy.ssafit.service;

import com.ssafy.ssafit.model.dto.PostDto;
import com.ssafy.ssafit.model.entity.Post;
import com.ssafy.ssafit.model.entity.User;
import com.ssafy.ssafit.model.repository.PostRepository;
import com.ssafy.ssafit.model.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PostService {
    
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    
    public PostService(PostRepository postRepository, UserRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }
    
    public List<PostDto> getAllPosts() {
        return postRepository.findAllByOrderByIdAsc().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public List<PostDto> getPostsByCategory(String category) {
        return postRepository.findByCategoryOrderByIdAsc(category).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public PostDto getPostById(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        post.setViewCount(post.getViewCount() + 1); // 조회수 증가
        return convertToDto(post);
    }
    
    public PostDto createPost(PostDto postDto) {
        User user = userRepository.findById(postDto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Post post = new Post();
        post.setTitle(postDto.getTitle());
        post.setContent(postDto.getContent());
        post.setCategory(postDto.getCategory());
        post.setUser(user);
        
        Post savedPost = postRepository.save(post);
        return convertToDto(savedPost);
    }
    
    public PostDto updatePost(Long id, PostDto postDto) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        
        post.setTitle(postDto.getTitle());
        post.setContent(postDto.getContent());
        post.setCategory(postDto.getCategory());
        
        Post updatedPost = postRepository.save(post);
        return convertToDto(updatedPost);
    }
    
    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }
    
    private PostDto convertToDto(Post post) {
        PostDto dto = new PostDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setCategory(post.getCategory());
        dto.setViewCount(post.getViewCount());
        dto.setUserId(post.getUser().getId());
        dto.setUserNickname(post.getUser().getNickname());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setCommentCount(post.getComments().size());
        return dto;
    }
}
