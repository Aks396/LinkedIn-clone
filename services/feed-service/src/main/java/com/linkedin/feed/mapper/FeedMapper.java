package com.linkedin.feed.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.linkedin.common.dto.CommentDTO;
import com.linkedin.common.dto.PostDTO;
import com.linkedin.feed.model.Comment;
import com.linkedin.feed.model.Post;

import java.util.Collections;
import java.util.List;

public class FeedMapper {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static PostDTO toDTO(Post post) {
        if (post == null) {
            return null;
        }

        List<String> mediaUrls = Collections.emptyList();
        if (post.getMediaUrlsJson() != null && !post.getMediaUrlsJson().isEmpty()) {
            try {
                mediaUrls = objectMapper.readValue(post.getMediaUrlsJson(), new TypeReference<List<String>>() {});
            } catch (Exception e) {
                // Fail-safe: fallback to empty list
            }
        }

        return PostDTO.builder()
                .id(post.getId().toString())
                .authorId(post.getAuthorId().toString())
                .content(post.getContent())
                .mediaUrls(mediaUrls)
                .likesCount(post.getLikesCount())
                .commentsCount(post.getCommentsCount())
                .createdAt(post.getCreatedAt())
                .build();
    }

    public static String toJson(List<String> list) {
        if (list == null) {
            return "[]";
        }
        try {
            return objectMapper.writeValueAsString(list);
        } catch (Exception e) {
            return "[]";
        }
    }

    public static CommentDTO toDTO(Comment comment) {
        if (comment == null) {
            return null;
        }
        return CommentDTO.builder()
                .id(comment.getId().toString())
                .postId(comment.getPost().getId().toString())
                .authorId(comment.getAuthorId().toString())
                .content(comment.getContent())
                .createdAt(comment.getCreatedAt())
                .build();
    }
}
