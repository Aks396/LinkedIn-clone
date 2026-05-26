package com.linkedin.messaging.repository;

import com.linkedin.messaging.model.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, UUID> {
    
    @Query("SELECT r FROM ChatRoom r WHERE :userId MEMBER OF r.memberIds")
    List<ChatRoom> findAllByUserId(@Param("userId") UUID userId);

    @Query("SELECT r FROM ChatRoom r WHERE :user1 MEMBER OF r.memberIds AND :user2 MEMBER OF r.memberIds")
    Optional<ChatRoom> findChatRoomBetweenUsers(@Param("user1") UUID user1, @Param("user2") UUID user2);
}
