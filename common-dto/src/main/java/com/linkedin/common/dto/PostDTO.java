package com.linkedin.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostDTO implements Serializable {
    private String id;
    private String authorId;
    private String content;
    private List<String> mediaUrls;
    private int likesCount;
    private int commentsCount;
    private LocalDateTime createdAt;
}
