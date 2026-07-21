package com.xu.kiko.server.pair;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "pairs")
public class PairEntity {
    @Id
    private UUID id;

    @Column(name = "user_a_id", nullable = false)
    private UUID userAId;

    @Column(name = "user_b_id", nullable = false)
    private UUID userBId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private PairStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getUserAId() { return userAId; }
    public void setUserAId(UUID userAId) { this.userAId = userAId; }
    public UUID getUserBId() { return userBId; }
    public void setUserBId(UUID userBId) { this.userBId = userBId; }
    public PairStatus getStatus() { return status; }
    public void setStatus(PairStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getEndedAt() { return endedAt; }
    public void setEndedAt(Instant endedAt) { this.endedAt = endedAt; }

    public UUID partnerId(UUID userId) {
        return userAId.equals(userId) ? userBId : userAId;
    }
}