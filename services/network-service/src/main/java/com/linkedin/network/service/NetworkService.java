package com.linkedin.network.service;

import com.linkedin.common.dto.ConnectionDTO;

import java.util.List;

public interface NetworkService {
    ConnectionDTO sendConnectionRequest(String requesterId, String targetUserId);
    ConnectionDTO acceptConnectionRequest(String addresseeId, String requesterId);
    void rejectConnectionRequest(String addresseeId, String requesterId);
    List<ConnectionDTO> getConnections(String userId);
    List<ConnectionDTO> getPendingRequests(String userId);
}
