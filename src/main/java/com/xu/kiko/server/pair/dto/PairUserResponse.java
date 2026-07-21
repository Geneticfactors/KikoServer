package com.xu.kiko.server.pair.dto;

import java.util.UUID;

public record PairUserResponse(
        UUID userId,
        String nickname,
        String inviteCode,
        int level
) {
}