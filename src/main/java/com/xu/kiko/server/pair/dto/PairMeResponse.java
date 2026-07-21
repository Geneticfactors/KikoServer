package com.xu.kiko.server.pair.dto;

public record PairMeResponse(
        String inviteCode,
        PairResponse pair,
        long pendingReceivedInvites,
        long pendingSentInvites
) {
}