package com.linkedin.messaging.mapper;

import com.linkedin.common.dto.ChatRoomDTO;
import com.linkedin.common.dto.MessageDTO;
import com.linkedin.messaging.model.ChatRoom;
import com.linkedin.messaging.model.Message;

import java.util.Collections;
import java.util.UUID;
import java.util.stream.Collectors;

public class MessagingMapper {

    public static ChatRoomDTO toDTO(ChatRoom room) {
        if (room == null) {
            return null;
        }
        return ChatRoomDTO.builder()
                .id(room.getId().toString())
                .memberIds(room.getMemberIds() != null ? 
                        room.getMemberIds().stream().map(UUID::toString).collect(Collectors.toList()) : 
                        Collections.emptyList())
                .createdAt(room.getCreatedAt())
                .build();
    }

    public static MessageDTO toDTO(Message message) {
        if (message == null) {
            return null;
        }
        return MessageDTO.builder()
                .id(message.getId().toString())
                .chatRoomId(message.getChatRoom().getId().toString())
                .senderId(message.getSenderId().toString())
                .content(message.getContent())
                .status(message.getStatus())
                .createdAt(message.getCreatedAt())
                .build();
    }
}
