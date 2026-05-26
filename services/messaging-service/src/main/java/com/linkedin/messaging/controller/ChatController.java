package com.linkedin.messaging.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.linkedin.common.dto.ChatRoomDTO;
import com.linkedin.common.dto.MessageDTO;
import com.linkedin.messaging.service.MessagingService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
public class ChatController {

    private final MessagingService messagingService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ChatController(MessagingService messagingService, RedisTemplate<String, Object> redisTemplate) {
        this.messagingService = messagingService;
        this.redisTemplate = redisTemplate;
    }

    // REST ENDPOINTS

    @PostMapping("/api/v1/chat/rooms")
    public ResponseEntity<ChatRoomDTO> createRoom(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody CreateRoomRequest payload) {
        return ResponseEntity.ok(messagingService.createChatRoom(userId, payload.getTargetUserId()));
    }

    @GetMapping("/api/v1/chat/rooms")
    public ResponseEntity<List<ChatRoomDTO>> getRooms(@RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(messagingService.getChatRooms(userId));
    }

    @GetMapping("/api/v1/chat/rooms/{roomId}/messages")
    public ResponseEntity<List<MessageDTO>> getMessages(
            @PathVariable("roomId") String roomId,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(messagingService.getMessages(roomId, page, size));
    }

    // WEBSOCKET STOMP MESSAGE MAPPING

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatMessagePayload payload, @Header("simpSessionId") String sessionId) {
        log.info("WebSocket message received from user: {} in room: {}", payload.getSenderId(), payload.getChatRoomId());
        
        try {
            // Save to MySQL DB
            MessageDTO savedDTO = messagingService.saveMessage(
                    payload.getChatRoomId(),
                    payload.getSenderId(),
                    payload.getContent()
            );

            // Publish message to Redis Pub/Sub so all replica nodes fetch and push it down WebSocket
            String jsonPayload = objectMapper.writeValueAsString(savedDTO);
            redisTemplate.convertAndSend("ws-chat-channel", jsonPayload);
            
        } catch (Exception ex) {
            log.error("Failed to process socket message payload: {}", ex.getMessage());
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRoomRequest {
        private String targetUserId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatMessagePayload {
        private String chatRoomId;
        private String senderId;
        private String content;
    }
}
