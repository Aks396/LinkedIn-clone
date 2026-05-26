package com.linkedin.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConnectionDTO implements Serializable {
    private String id;
    private String requesterId;
    private String addresseeId;
    private String status;
    private LocalDateTime createdAt;
}
