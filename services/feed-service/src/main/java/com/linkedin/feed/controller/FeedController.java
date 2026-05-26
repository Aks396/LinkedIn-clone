package com.linkedin.feed.controller;

import com.linkedin.common.dto.CommentDTO;
import com.linkedin.common.dto.CreatePostDTO;
import com.linkedin.common.dto.PostDTO;
import com.linkedin.feed.service.FeedService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/posts")
public class FeedController {

    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    @PostMapping
    public ResponseEntity<PostDTO> createPost(
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody CreatePostDTO createPostDTO) {
        return ResponseEntity.ok(feedService.createPost(userId, createPostDTO));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostDTO> getPost(@PathVariable("postId") String postId) {
        return ResponseEntity.ok(feedService.getPost(postId));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable("postId") String postId) {
        feedService.deletePost(userId, postId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<PostDTO>> getFeed(
            @RequestHeader("X-User-Id") String userId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(feedService.getFeed(userId, page, size));
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<Void> likePost(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable("postId") String postId) {
        feedService.likePost(userId, postId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{postId}/comments")
    public ResponseEntity<CommentDTO> addComment(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable("postId") String postId,
            @RequestBody CommentRequest payload) {
        return ResponseEntity.ok(feedService.addComment(userId, postId, payload.getContent()));
    }

    @GetMapping("/{postId}/comments")
    public ResponseEntity<List<CommentDTO>> getComments(
            @PathVariable("postId") String postId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(feedService.getComments(postId, page, size));
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CommentRequest {
        private String content;
    }
}
