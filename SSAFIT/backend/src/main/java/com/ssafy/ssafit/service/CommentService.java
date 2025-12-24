package com.ssafy.ssafit.service;

import com.ssafy.ssafit.model.dto.CommentDto;
import com.ssafy.ssafit.model.entity.Comment;
import com.ssafy.ssafit.model.entity.Post;
import com.ssafy.ssafit.model.entity.User;
import com.ssafy.ssafit.model.repository.CommentRepository;
import com.ssafy.ssafit.model.repository.PostRepository;
import com.ssafy.ssafit.model.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CommentService {
    
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    
    public CommentService(CommentRepository commentRepository, PostRepository postRepository, UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }
    
    public List<CommentDto> getCommentsByPostId(Long postId) {
        return commentRepository.findByPostIdAndParentIsNullOrderByCreatedAtAsc(postId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    public CommentDto createComment(CommentDto commentDto) {
        Post post = postRepository.findById(commentDto.getPostId())
                .orElseThrow(() -> new RuntimeException("Post not found"));
        User user = userRepository.findById(commentDto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Comment comment = new Comment();
        comment.setPost(post);
        comment.setUser(user);
        comment.setContent(commentDto.getContent());
        
        if (commentDto.getParentId() != null) {
            Comment parent = commentRepository.findById(commentDto.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent comment not found"));
            comment.setParent(parent);
        }
        
        Comment savedComment = commentRepository.save(comment);
        return convertToDto(savedComment);
    }
    
    public CommentDto updateComment(Long id, CommentDto commentDto) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        
        comment.setContent(commentDto.getContent());
        Comment updatedComment = commentRepository.save(comment);
        return convertToDto(updatedComment);
    }
    
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }
    
    private CommentDto convertToDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setPostId(comment.getPost().getId());
        dto.setUserId(comment.getUser().getId());
        dto.setUserNickname(comment.getUser().getNickname());
        dto.setContent(comment.getContent());
        dto.setCreatedAt(comment.getCreatedAt());
        
        if (comment.getParent() != null) {
            dto.setParentId(comment.getParent().getId());
            dto.setParentNickname(comment.getParent().getUser().getNickname());
        }
        
        if (comment.getChildren() != null && !comment.getChildren().isEmpty()) {
            dto.setChildren(comment.getChildren().stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }
}
