package com.xu.kiko.server.pair.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePairInviteRequest(
        @NotBlank
        @Size(min = 6, max = 6)
        String receiverInviteCode
) {
}