package com.linkedin.network.service.impl;

import com.linkedin.common.dto.ConnectionDTO;
import com.linkedin.network.model.Connection;
import com.linkedin.network.repository.ConnectionRepository;
import com.linkedin.network.service.NetworkService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NetworkServiceImpl implements NetworkService {

    private final ConnectionRepository connectionRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public NetworkServiceImpl(ConnectionRepository connectionRepository, KafkaTemplate<String, Object> kafkaTemplate) {
        this.connectionRepository = connectionRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    @Transactional
    public ConnectionDTO sendConnectionRequest(String requesterId, String targetUserId) {
        UUID reqId = UUID.fromString(requesterId);
        UUID targetId = UUID.fromString(targetUserId);

        if (reqId.equals(targetId)) {
            throw new IllegalArgumentException("You cannot connect with yourself!");
        }

        if (connectionRepository.findByRequesterIdAndAddresseeId(reqId, targetId).isPresent() ||
            connectionRepository.findByRequesterIdAndAddresseeId(targetId, reqId).isPresent()) {
            throw new IllegalArgumentException("Connection or request already exists between these users.");
        }

        Connection connection = Connection.builder()
                .requesterId(reqId)
                .addresseeId(targetId)
                .status("PENDING")
                .build();

        Connection saved = connectionRepository.save(connection);
        
        // Notify notification service asynchronously via Kafka
        sendKafkaEvent("connection-requested", saved);

        return toDTO(saved);
    }

    @Override
    @Transactional
    public ConnectionDTO acceptConnectionRequest(String addresseeId, String requesterId) {
        UUID addId = UUID.fromString(addresseeId);
        UUID reqId = UUID.fromString(requesterId);

        Connection connection = connectionRepository.findByRequesterIdAndAddresseeId(reqId, addId)
                .orElseThrow(() -> new IllegalArgumentException("Pending connection request not found"));

        if (!"PENDING".equals(connection.getStatus())) {
            throw new IllegalArgumentException("Connection request is not pending");
        }

        connection.setStatus("ACCEPTED");
        Connection saved = connectionRepository.save(connection);

        // Notify downstream via Kafka for feed caching and analytics updates
        sendKafkaEvent("connection-accepted", saved);

        return toDTO(saved);
    }

    @Override
    @Transactional
    public void rejectConnectionRequest(String addresseeId, String requesterId) {
        UUID addId = UUID.fromString(addresseeId);
        UUID reqId = UUID.fromString(requesterId);

        Connection connection = connectionRepository.findByRequesterIdAndAddresseeId(reqId, addId)
                .orElseThrow(() -> new IllegalArgumentException("Pending connection request not found"));

        connectionRepository.delete(connection);
        
        // Asynchronously notify
        sendKafkaEvent("connection-rejected", connection);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConnectionDTO> getConnections(String userId) {
        UUID uId = UUID.fromString(userId);
        return connectionRepository.findConnectionsForUser(uId, "ACCEPTED")
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConnectionDTO> getPendingRequests(String userId) {
        UUID uId = UUID.fromString(userId);
        return connectionRepository.findAllByAddresseeIdAndStatus(uId, "PENDING")
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private ConnectionDTO toDTO(Connection connection) {
        return ConnectionDTO.builder()
                .id(connection.getId().toString())
                .requesterId(connection.getRequesterId().toString())
                .addresseeId(connection.getAddresseeId().toString())
                .status(connection.getStatus())
                .createdAt(connection.getCreatedAt())
                .build();
    }

    private void sendKafkaEvent(String eventType, Connection connection) {
        try {
            ConnectionEvent event = new ConnectionEvent(
                    eventType,
                    connection.getId().toString(),
                    connection.getRequesterId().toString(),
                    connection.getAddresseeId().toString(),
                    LocalDateTime.now().toString()
            );
            kafkaTemplate.send("connection-topic", connection.getRequesterId().toString(), event);
        } catch (Exception ex) {
            log.error("Failed to publish connection event to Kafka: {}", ex.getMessage());
            // Fail-safe: do not crash transactional DB commit if broker is down
        }
    }

    @lombok.Data
    @lombok.AllArgsConstructor
    public static class ConnectionEvent implements Serializable {
        private String eventType;
        private String connectionId;
        private String requesterId;
        private String addresseeId;
        private String timestamp;
    }
}
