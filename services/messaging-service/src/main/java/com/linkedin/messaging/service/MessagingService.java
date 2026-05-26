package com.linkedin.messaging.service;

import com.linkedin.common.dto.ChatRoomDTO;
import com.linkedin.common.dto.MessageDTO;

import java.util.List;

public interface MessagingService {
    ChatRoomDTO createChatRoom(String user1, String user2);
    List<ChatRoomDTO> getChatRooms(String userId);
    MessageDTO saveMessage(String chatRoomId, String senderId, String content);
    List<MessageDTO> getMessages(String chatRoomId, int page, int size);
}
