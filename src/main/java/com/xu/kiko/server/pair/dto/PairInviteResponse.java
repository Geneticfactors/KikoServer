package com.xu.kiko.server.pair.dto;

import java.time.Instant;
import java.util.UUID;

public record PairInviteResponse(
        UUID id,
        PairUserResponse sender,
        PairUserResponse receiver,
        String status,
        Instant createdAt,
        Instant respondedAt,
        Instant expiresAt
) {
}