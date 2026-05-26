package com.linkedin.messaging.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.linkedin.common.dto.MessageDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class RedisMessageSubscriber implements MessageListener {

    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RedisMessageSubscriber(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            String body = new String(message.getBody());
            MessageDTO messageDTO = objectMapper.readValue(body, MessageDTO.class);
            
            log.info("Received message via Redis Pub/Sub: routing to user: {}", messageDTO.getSenderId());
            
            // Forward message to user queue
            messagingTemplate.convertAndSendToUser(
                    messageDTO.getSenderId(), // Or target recipient id parsed from payload
                    "/queue/messages",
                    messageDTO
            );
        } catch (Exception ex) {
            log.error("Failed to parse and route Redis pub/sub message: {}", ex.getMessage());
        }
    }
}
