CREATE TABLE IF NOT EXISTS connections (
    id BINARY(16) NOT NULL,
    requester_id BINARY(16) NOT NULL,
    addressee_id BINARY(16) NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_connections_pair UNIQUE KEY (requester_id, addressee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_connections_requester_status ON connections(requester_id, status);
CREATE INDEX idx_connections_addressee_status ON connections(addressee_id, status);
