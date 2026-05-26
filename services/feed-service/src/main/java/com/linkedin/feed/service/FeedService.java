package com.linkedin.feed.service;

import com.linkedin.common.dto.CommentDTO;
import com.linkedin.common.dto.CreatePostDTO;
import com.linkedin.common.dto.PostDTO;

import java.util.List;

public interface FeedService {
    PostDTO createPost(String authorId, CreatePostDTO createPostDTO);
    PostDTO getPost(String postId);
    void deletePost(String authorId, String postId);
    List<PostDTO> getFeed(String userId, int page, int size);
    void likePost(String userId, String postId);
    CommentDTO addComment(String authorId, String postId, String content);
    List<CommentDTO> getComments(String postId, int page, int size);
}
