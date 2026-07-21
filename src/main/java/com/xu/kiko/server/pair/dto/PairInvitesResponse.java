package com.xu.kiko.server.pair.dto;

import java.util.List;

public record PairInvitesResponse(
        List<PairInviteResponse> received,
        List<PairInviteResponse> sent
) {
}