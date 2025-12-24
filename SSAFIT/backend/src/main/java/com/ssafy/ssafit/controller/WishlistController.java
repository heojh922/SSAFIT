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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ssafy.ssafit.model.dto.UserDto;
import com.ssafy.ssafit.model.dto.VideoDto;
import com.ssafy.ssafit.service.WishlistService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/wishlist")
public class WishlistController {
    
    private final WishlistService wishlistService;
    
    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }
    
    @PostMapping("/{videoId}")
    public ResponseEntity<?> addWishlist(@PathVariable Long videoId, HttpSession session) {
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        
        wishlistService.addWishlist(loginUser.getId(), videoId);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "찜 목록에 추가되었습니다.");
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{videoId}")
    public ResponseEntity<?> removeWishlist(@PathVariable Long videoId, HttpSession session) {
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        
        wishlistService.removeWishlist(loginUser.getId(), videoId);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "찜 목록에서 제거되었습니다.");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/check/{videoId}")
    public ResponseEntity<?> checkWishlist(@PathVariable Long videoId, HttpSession session) {
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        boolean isWishlisted = false;
        if (loginUser != null) {
            isWishlisted = wishlistService.isWishlisted(loginUser.getId(), videoId);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("isWishlisted", isWishlisted);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<VideoDto>> getUserWishlist(@PathVariable Long userId) {
        return ResponseEntity.ok(wishlistService.getUserWishlist(userId));
    }
    
    @GetMapping("/my")
    public ResponseEntity<?> getMyWishlist(HttpSession session) {
        UserDto loginUser = (UserDto) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        return ResponseEntity.ok(wishlistService.getUserWishlist(loginUser.getId()));
    }
}
