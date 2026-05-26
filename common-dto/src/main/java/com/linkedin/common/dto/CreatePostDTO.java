package com.linkedin.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostDTO implements Serializable {
    @NotBlank(message = "Post content cannot be empty")
    private String content;

    private List<String> mediaUrls;
}
