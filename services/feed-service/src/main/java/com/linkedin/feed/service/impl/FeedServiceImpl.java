package com.linkedin.feed.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.linkedin.common.dto.CommentDTO;
import com.linkedin.common.dto.ConnectionDTO;
import com.linkedin.common.dto.CreatePostDTO;
import com.linkedin.common.dto.PostDTO;
import com.linkedin.feed.mapper.FeedMapper;
import com.linkedin.feed.model.Comment;
import com.linkedin.feed.model.Post;
import com.linkedin.feed.model.PostLike;
import com.linkedin.feed.repository.CommentRepository;
import com.linkedin.feed.repository.PostLikeRepository;
import com.linkedin.feed.repository.PostRepository;
import com.linkedin.feed.service.FeedService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class FeedServiceImpl implements FeedService {

    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final CommentRepository commentRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public FeedServiceImpl(PostRepository postRepository,
                           PostLikeRepository postLikeRepository,
                           CommentRepository commentRepository,
                           RedisTemplate<String, Object> redisTemplate,
                           KafkaTemplate<String, Object> kafkaTemplate,
                           RestTemplate restTemplate) {
        this.postRepository = postRepository;
        this.postLikeRepository = postLikeRepository;
        this.commentRepository = commentRepository;
        this.redisTemplate = redisTemplate;
        this.kafkaTemplate = kafkaTemplate;
        this.restTemplate = restTemplate;
    }

    @Override
    @Transactional
    public PostDTO createPost(String authorId, CreatePostDTO createPostDTO) {
        UUID authId = UUID.fromString(authorId);
        Post post = Post.builder()
                .authorId(authId)
                .content(createPostDTO.getContent())
                .mediaUrlsJson(FeedMapper.toJson(createPostDTO.getMediaUrls()))
                .likesCount(0)
                .commentsCount(0)
                .build();

        Post saved = postRepository.save(post);
        PostDTO postDTO = FeedMapper.toDTO(saved);

        // Publish event to Kafka
        sendKafkaEvent("post-published", saved);

        // Invalidate the author's own cached feed timeline
        invalidateCache(authorId);

        return postDTO;
    }

    @Override
    @Transactional(readOnly = true)
    public PostDTO getPost(String postId) {
        Post post = postRepository.findById(UUID.fromString(postId))
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));
        return FeedMapper.toDTO(post);
    }

    @Override
    @Transactional
    public void deletePost(String authorId, String postId) {
        UUID postUUID = UUID.fromString(postId);
        Post post = postRepository.findById(postUUID)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        if (!post.getAuthorId().toString().equals(authorId)) {
            throw new IllegalStateException("You are not authorized to delete this post");
        }

        postRepository.delete(post);
        invalidateCache(authorId);
        sendKafkaEvent("post-deleted", post);
    }

    @Override
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public List<PostDTO> getFeed(String userId, int page, int size) {
        String cacheKey = "feed:timeline:" + userId;
        
        // Try reading from Redis Cache (for the first page of feed)
        if (page == 0) {
            try {
                List<Object> cachedFeed = redisTemplate.opsForList().range(cacheKey, 0, size - 1);
                if (cachedFeed != null && !cachedFeed.isEmpty()) {
                    log.info("Serving feed timeline from Redis cache for user: {}", userId);
                    return cachedFeed.stream()
                            .map(obj -> objectMapper.convertValue(obj, PostDTO.class))
                            .collect(Collectors.toList());
                }
            } catch (Exception ex) {
                log.warn("Failed to retrieve feed from Redis cache: {}", ex.getMessage());
            }
        }

        // Cache miss: retrieve connection list from network-service
        log.info("Cache miss or paginated query. Generating feed timeline for user: {}", userId);
        List<UUID> activeUserIds = new ArrayList<>();
        activeUserIds.add(UUID.fromString(userId)); // Always include user's own posts

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-User-Id", userId);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<ConnectionDTO[]> response = restTemplate.exchange(
                    "http://network-service/api/v1/network/connections",
                    HttpMethod.GET,
                    entity,
                    ConnectionDTO[].class
            );

            if (response.getBody() != null) {
                for (ConnectionDTO conn : response.getBody()) {
                    String friendId = conn.getRequesterId().equals(userId) ? conn.getAddresseeId() : conn.getRequesterId();
                    activeUserIds.add(UUID.fromString(friendId));
                }
            }
        } catch (Exception ex) {
            log.error("Failed to fetch connection network for feed fan-out: {}", ex.getMessage());
            // Fallback: load only user's own posts if network service is down
        }

        // Fetch posts from database
        Pageable pageable = PageRequest.of(page, size);
        List<PostDTO> posts = postRepository.findAllByAuthorIdInOrderByCreatedAtDesc(activeUserIds, pageable)
                .getContent()
                .stream()
                .map(FeedMapper::toDTO)
                .collect(Collectors.toList());

        // Cache page 0 of feed timeline in Redis with 1-hour TTL
        if (page == 0 && !posts.isEmpty()) {
            try {
                redisTemplate.delete(cacheKey);
                redisTemplate.opsForList().rightPushAll(cacheKey, posts.toArray());
                redisTemplate.expire(cacheKey, 1, TimeUnit.HOURS);
            } catch (Exception ex) {
                log.error("Failed to write feed timeline to Redis cache: {}", ex.getMessage());
            }
        }

        return posts;
    }

    @Override
    @Transactional
    public void likePost(String userId, String postId) {
        UUID postUUID = UUID.fromString(postId);
        UUID userUUID = UUID.fromString(userId);

        Post post = postRepository.findById(postUUID)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        Optional<PostLike> existingLike = postLikeRepository.findByPostIdAndUserId(postUUID, userUUID);

        if (existingLike.isPresent()) {
            // Unlike post
            postLikeRepository.delete(existingLike.get());
            post.setLikesCount(Math.max(0, post.getLikesCount() - 1));
        } else {
            // Like post
            PostLike postLike = PostLike.builder()
                    .post(post)
                    .userId(userUUID)
                    .build();
            postLikeRepository.save(postLike);
            post.setLikesCount(post.getLikesCount() + 1);
        }

        postRepository.save(post);
        invalidateCache(post.getAuthorId().toString());
    }

    @Override
    @Transactional
    public CommentDTO addComment(String authorId, String postId, String content) {
        UUID postUUID = UUID.fromString(postId);
        Post post = postRepository.findById(postUUID)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        Comment comment = Comment.builder()
                .post(post)
                .authorId(UUID.fromString(authorId))
                .content(content)
                .build();

        Comment saved = commentRepository.save(comment);

        post.setCommentsCount(post.getCommentsCount() + 1);
        postRepository.save(post);

        invalidateCache(post.getAuthorId().toString());

        return FeedMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentDTO> getComments(String postId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return commentRepository.findAllByPostIdOrderByCreatedAtDesc(UUID.fromString(postId), pageable)
                .getContent()
                .stream()
                .map(FeedMapper::toDTO)
                .collect(Collectors.toList());
    }

    private void invalidateCache(String userId) {
        try {
            String cacheKey = "feed:timeline:" + userId;
            redisTemplate.delete(cacheKey);
            // In a production design, we would also invalidate or update active connections' feeds
        } catch (Exception ex) {
            log.error("Failed to invalidate Redis cache: {}", ex.getMessage());
        }
    }

    private void sendKafkaEvent(String eventType, Post post) {
        try {
            PostEvent event = new PostEvent(
                    eventType,
                    post.getId().toString(),
                    post.getAuthorId().toString(),
                    post.getContent(),
                    LocalDateTime.now().toString()
            );
            kafkaTemplate.send("post-topic", post.getAuthorId().toString(), event);
        } catch (Exception ex) {
            log.error("Failed to publish post event to Kafka: {}", ex.getMessage());
        }
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    public static class PostEvent implements Serializable {
        private String eventType;
        private String postId;
        private String authorId;
        private String content;
        private String timestamp;
    }
}
