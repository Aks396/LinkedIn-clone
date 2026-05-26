package com.linkedin.network.controller;

import com.linkedin.common.dto.ConnectionDTO;
import com.linkedin.network.service.NetworkService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/network")
public class NetworkController {

    private final NetworkService networkService;

    public NetworkController(NetworkService networkService) {
        this.networkService = networkService;
    }

    @PostMapping("/connect")
    public ResponseEntity<ConnectionDTO> connect(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody ConnectRequest payload) {
        return ResponseEntity.ok(networkService.sendConnectionRequest(userId, payload.getTargetUserId()));
    }

    @PostMapping("/requests/{requesterId}/accept")
    public ResponseEntity<ConnectionDTO> accept(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable("requesterId") String requesterId) {
        return ResponseEntity.ok(networkService.acceptConnectionRequest(userId, requesterId));
    }

    @DeleteMapping("/requests/{requesterId}/reject")
    public ResponseEntity<Void> reject(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable("requesterId") String requesterId) {
        networkService.rejectConnectionRequest(userId, requesterId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/connections")
    public ResponseEntity<List<ConnectionDTO>> getConnections(@RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(networkService.getConnections(userId));
    }

    @GetMapping("/requests/pending")
    public ResponseEntity<List<ConnectionDTO>> getPendingRequests(@RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(networkService.getPendingRequests(userId));
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ConnectRequest {
        private String targetUserId;
    }
}
