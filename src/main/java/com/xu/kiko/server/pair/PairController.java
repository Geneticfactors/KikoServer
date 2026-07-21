package com.xu.kiko.server.pair;

import com.xu.kiko.server.auth.CurrentUser;
import com.xu.kiko.server.common.ApiResponse;
import com.xu.kiko.server.pair.dto.CreatePairInviteRequest;
import com.xu.kiko.server.pair.dto.PairInviteResponse;
import com.xu.kiko.server.pair.dto.PairInvitesResponse;
import com.xu.kiko.server.pair.dto.PairMeResponse;
import com.xu.kiko.server.pair.dto.PairSummaryResponse;
import com.xu.kiko.server.user.CurrentUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class PairController {
    private final PairService pairService;

    public PairController(PairService pairService) {
        this.pairService = pairService;
    }

    @GetMapping("/api/v1/pairs/me")
    public ApiResponse<PairMeResponse> me(@CurrentUser CurrentUserPrincipal currentUser) {
        return ApiResponse.success(pairService.me(currentUser.id()));
    }

    @PostMapping("/api/v1/pair-invites")
    public ApiResponse<PairInviteResponse> createInvite(
            @CurrentUser CurrentUserPrincipal currentUser,
            @Valid @RequestBody CreatePairInviteRequest request
    ) {
        return ApiResponse.success(pairService.createInvite(currentUser.id(), request));
    }

    @GetMapping("/api/v1/pair-invites/me")
    public ApiResponse<PairInvitesResponse> invites(@CurrentUser CurrentUserPrincipal currentUser) {
        return ApiResponse.success(pairService.invites(currentUser.id()));
    }

    @PostMapping("/api/v1/pair-invites/{inviteId}/accept")
    public ApiResponse<PairInviteResponse> accept(
            @CurrentUser CurrentUserPrincipal currentUser,
            @PathVariable UUID inviteId
    ) {
        return ApiResponse.success(pairService.accept(currentUser.id(), inviteId));
    }

    @PostMapping("/api/v1/pair-invites/{inviteId}/reject")
    public ApiResponse<PairInviteResponse> reject(
            @CurrentUser CurrentUserPrincipal currentUser,
            @PathVariable UUID inviteId
    ) {
        return ApiResponse.success(pairService.reject(currentUser.id(), inviteId));
    }

    @PostMapping("/api/v1/pair-invites/{inviteId}/cancel")
    public ApiResponse<PairInviteResponse> cancel(
            @CurrentUser CurrentUserPrincipal currentUser,
            @PathVariable UUID inviteId
    ) {
        return ApiResponse.success(pairService.cancel(currentUser.id(), inviteId));
    }

    @DeleteMapping("/api/v1/pairs/me")
    public ApiResponse<Void> deleteMe(@CurrentUser CurrentUserPrincipal currentUser) {
        pairService.deleteMe(currentUser.id());
        return ApiResponse.success(null);
    }

    @GetMapping("/api/v1/pairs/me/summary")
    public ApiResponse<PairSummaryResponse> summary(@CurrentUser CurrentUserPrincipal currentUser) {
        return ApiResponse.success(pairService.summary(currentUser.id()));
    }
}