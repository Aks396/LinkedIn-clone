package com.linkedin.messaging.service.impl;

import com.linkedin.common.dto.ChatRoomDTO;
import com.linkedin.common.dto.MessageDTO;
import com.linkedin.messaging.mapper.MessagingMapper;
import com.linkedin.messaging.model.ChatRoom;
import com.linkedin.messaging.model.Message;
import com.linkedin.messaging.repository.ChatRoomRepository;
import com.linkedin.messaging.repository.MessageRepository;
import com.linkedin.messaging.service.MessagingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MessagingServiceImpl implements MessagingService {

    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public MessagingServiceImpl(ChatRoomRepository chatRoomRepository,
                                MessageRepository messageRepository,
                                KafkaTemplate<String, Object> kafkaTemplate) {
        this.chatRoomRepository = chatRoomRepository;
        this.messageRepository = messageRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    @Transactional
    public ChatRoomDTO createChatRoom(String user1, String user2) {
        UUID u1 = UUID.fromString(user1);
        UUID u2 = UUID.fromString(user2);

        Optional<ChatRoom> existing = chatRoomRepository.findChatRoomBetweenUsers(u1, u2);
        if (existing.isPresent()) {
            return MessagingMapper.toDTO(existing.get());
        }

        ChatRoom chatRoom = ChatRoom.builder()
                .id(UUID.randomUUID())
                .memberIds(Arrays.asList(u1, u2))
                .build();

        ChatRoom saved = chatRoomRepository.save(chatRoom);
        return MessagingMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatRoomDTO> getChatRooms(String userId) {
        UUID uId = UUID.fromString(userId);
        return chatRoomRepository.findAllByUserId(uId)
                .stream()
                .map(MessagingMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public MessageDTO saveMessage(String chatRoomId, String senderId, String content) {
        UUID roomUUID = UUID.fromString(chatRoomId);
        ChatRoom chatRoom = chatRoomRepository.findById(roomUUID)
                .orElseThrow(() -> new IllegalArgumentException("Chat room not found"));

        Message message = Message.builder()
                .chatRoom(chatRoom)
                .senderId(UUID.fromString(senderId))
                .content(content)
                .build();

        Message saved = messageRepository.save(message);

        // Publish to Kafka for async processes (e.g. notifications, offline indexing)
        sendKafkaEvent("message-sent", saved);

        return MessagingMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageDTO> getMessages(String chatRoomId, int page, int size) {
        UUID roomUUID = UUID.fromString(chatRoomId);
        Pageable pageable = PageRequest.of(page, size);
        return messageRepository.findAllByChatRoomIdOrderByCreatedAtDesc(roomUUID, pageable)
                .getContent()
                .stream()
                .map(MessagingMapper::toDTO)
                .collect(Collectors.toList());
    }

    private void sendKafkaEvent(String eventType, Message msg) {
        try {
            MessageEvent event = new MessageEvent(
                    eventType,
                    msg.getId().toString(),
                    msg.getChatRoom().getId().toString(),
                    msg.getSenderId().toString(),
                    LocalDateTime.now().toString()
            );
            kafkaTemplate.send("message-topic", msg.getChatRoom().getId().toString(), event);
        } catch (Exception ex) {
            log.error("Failed to publish message event to Kafka: {}", ex.getMessage());
        }
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    public static class MessageEvent implements Serializable {
        private String eventType;
        private String messageId;
        private String chatRoomId;
        private String senderId;
        private String timestamp;
    }
}
