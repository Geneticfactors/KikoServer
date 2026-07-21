package com.xu.kiko.server.pair.dto;

import java.time.Instant;
import java.util.UUID;

public record PairResponse(
        UUID id,
        String status,
        PairUserResponse partner,
        Instant createdAt,
        Instant endedAt
) {
}