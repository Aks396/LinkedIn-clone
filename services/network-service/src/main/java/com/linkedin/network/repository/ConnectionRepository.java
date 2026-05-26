package com.linkedin.network.repository;

import com.linkedin.network.model.Connection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConnectionRepository extends JpaRepository<Connection, UUID> {
    Optional<Connection> findByRequesterIdAndAddresseeId(UUID requesterId, UUID addresseeId);

    List<Connection> findAllByRequesterIdAndStatus(UUID requesterId, String status);

    List<Connection> findAllByAddresseeIdAndStatus(UUID addresseeId, String status);

    @Query("SELECT c FROM Connection c WHERE (c.requesterId = :userId OR c.addresseeId = :userId) AND c.status = :status")
    List<Connection> findConnectionsForUser(@Param("userId") UUID userId, @Param("status") String status);

    @Query("SELECT COUNT(c) > 0 FROM Connection c WHERE " +
           "((c.requesterId = :user1 AND c.addresseeId = :user2) OR (c.requesterId = :user2 AND c.addresseeId = :user1)) " +
           "AND c.status = 'ACCEPTED'")
    boolean areConnected(@Param("user1") UUID user1, @Param("user2") UUID user2);
}
