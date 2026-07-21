package com.xu.kiko.server.pair;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class PairControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void registrationReturnsSixCharacterInviteCode() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "Pair Code",
                                  "email": "pair-code@example.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.inviteCode", matchesPattern("[A-Z0-9]{6}")));
    }

    @Test
    void pairEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/pairs/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));

        mockMvc.perform(get("/api/v1/pair-invites/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void inviteAcceptSummaryAndDeletePair() throws Exception {
        RegisteredUser sender = register("pair-sender@example.com", "Pair Sender");
        RegisteredUser receiver = register("pair-receiver@example.com", "Pair Receiver");

        UUID inviteId = createInvite(sender.accessToken(), receiver.inviteCode())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.receiver.inviteCode").value(receiver.inviteCode()))
                .andReturnInviteId();

        mockMvc.perform(get("/api/v1/pair-invites/me")
                        .header("Authorization", "Bearer " + receiver.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.received[0].id").value(inviteId.toString()));

        mockMvc.perform(post("/api/v1/pair-invites/{inviteId}/accept", inviteId)
                        .header("Authorization", "Bearer " + receiver.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACCEPTED"));

        mockMvc.perform(get("/api/v1/pairs/me")
                        .header("Authorization", "Bearer " + sender.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.inviteCode").value(sender.inviteCode()))
                .andExpect(jsonPath("$.data.pair.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.pair.partner.userId").value(receiver.userId().toString()));

        Instant focusTime = focusTimeAfterPairCreated(sender.accessToken());
        uploadFocusSession(sender.accessToken(), UUID.randomUUID(), "COMPLETED", 1_200, focusTime, null)
                .andExpect(status().isOk());
        uploadFocusSession(receiver.accessToken(), UUID.randomUUID(), "COMPLETED", 1_800, focusTime, null)
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/pairs/me/summary")
                        .header("Authorization", "Bearer " + sender.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.partner.userId").value(receiver.userId().toString()))
                .andExpect(jsonPath("$.data.myTodayFocusMinutes").value(20))
                .andExpect(jsonPath("$.data.partnerTodayFocusMinutes").value(30))
                .andExpect(jsonPath("$.data.bothCompletedToday").value(true))
                .andExpect(jsonPath("$.data.weekPairFocusMinutes").value(50))
                .andExpect(jsonPath("$.data.pairStreakDays").value(1));

        mockMvc.perform(delete("/api/v1/pairs/me")
                        .header("Authorization", "Bearer " + sender.accessToken()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/pairs/me")
                        .header("Authorization", "Bearer " + sender.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pair", nullValue()));
    }

    @Test
    void inviteValidationAndPermissions() throws Exception {
        RegisteredUser sender = register("pair-validation-sender@example.com", "Pair Validation Sender");
        RegisteredUser receiver = register("pair-validation-receiver@example.com", "Pair Validation Receiver");
        RegisteredUser other = register("pair-validation-other@example.com", "Pair Validation Other");

        createInvite(sender.accessToken(), sender.inviteCode())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_REQUEST"));

        createInvite(sender.accessToken(), "ZZZZZZ")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));

        UUID inviteId = createInvite(sender.accessToken(), receiver.inviteCode())
                .andExpect(status().isOk())
                .andReturnInviteId();

        mockMvc.perform(post("/api/v1/pair-invites/{inviteId}/accept", inviteId)
                        .header("Authorization", "Bearer " + other.accessToken()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("FORBIDDEN"));

        mockMvc.perform(post("/api/v1/pair-invites/{inviteId}/cancel", inviteId)
                        .header("Authorization", "Bearer " + sender.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));
    }

    @Test
    void activePairBlocksAdditionalPairAndPairXpIsRecalculatedForBothUsers() throws Exception {
        RegisteredUser a = register("pair-xp-a@example.com", "Pair XP A");
        RegisteredUser b = register("pair-xp-b@example.com", "Pair XP B");
        RegisteredUser c = register("pair-xp-c@example.com", "Pair XP C");
        UUID inviteId = createInvite(a.accessToken(), b.inviteCode()).andExpect(status().isOk()).andReturnInviteId();
        mockMvc.perform(post("/api/v1/pair-invites/{inviteId}/accept", inviteId)
                        .header("Authorization", "Bearer " + b.accessToken()))
                .andExpect(status().isOk());

        createInvite(c.accessToken(), a.inviteCode())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_REQUEST"));

        Instant now = focusTimeAfterPairCreated(a.accessToken());
        uploadFocusSession(a.accessToken(), UUID.randomUUID(), "COMPLETED", 1_200, now, null)
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/levels/me")
                        .header("Authorization", "Bearer " + a.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalXp").value(30));

        uploadFocusSession(b.accessToken(), UUID.randomUUID(), "COMPLETED", 1_200, now, null)
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/levels/me")
                        .header("Authorization", "Bearer " + a.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalXp").value(50));
        mockMvc.perform(get("/api/v1/levels/me")
                        .header("Authorization", "Bearer " + b.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalXp").value(50));

        mockMvc.perform(post("/api/v1/levels/me/recalculate")
                        .header("Authorization", "Bearer " + a.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalXp").value(50));
    }

    private RegisteredUser register(String email, String nickname) throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "%s",
                                  "email": "%s",
                                  "password": "password123"
                                }
                                """.formatted(nickname, email)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.inviteCode", matchesPattern("[A-Z0-9]{6}")))
                .andExpect(jsonPath("$.data.accessToken", not(nullValue())))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return new RegisteredUser(
                UUID.fromString(JsonPath.read(response, "$.data.user.id")),
                JsonPath.read(response, "$.data.accessToken"),
                JsonPath.read(response, "$.data.user.inviteCode")
        );
    }

    private InviteResultActions createInvite(String accessToken, String receiverInviteCode) throws Exception {
        return new InviteResultActions(mockMvc.perform(post("/api/v1/pair-invites")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "receiverInviteCode": "%s"
                        }
                        """.formatted(receiverInviteCode))));
    }


    private Instant focusTimeAfterPairCreated(String accessToken) throws Exception {
        String response = mockMvc.perform(get("/api/v1/pairs/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Instant focusTime = Instant.parse(JsonPath.read(response, "$.data.pair.createdAt")).plusMillis(1);
        long waitMillis = focusTime.toEpochMilli() - Instant.now().toEpochMilli();
        if (waitMillis > 0) {
            Thread.sleep(waitMillis + 5);
        }
        return focusTime;
    }
    private org.springframework.test.web.servlet.ResultActions uploadFocusSession(
            String accessToken,
            UUID sessionId,
            String status,
            long focusedDurationSeconds,
            Instant startedAt,
            Instant deletedAt
    ) throws Exception {
        String deletedAtValue = deletedAt == null ? "null" : "\"%s\"".formatted(deletedAt);
        return mockMvc.perform(post("/api/v1/focus-sessions/batch")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "focusSessions": [
                            {
                              "id": "%s",
                              "taskId": null,
                              "plannedDurationSeconds": 1500,
                              "focusedDurationSeconds": %d,
                              "startedAt": "%s",
                              "lastStartedAt": "%s",
                              "endedAt": "%s",
                              "status": "%s",
                              "createdAt": "%s",
                              "updatedAt": "%s",
                              "deletedAt": %s
                            }
                          ]
                        }
                        """.formatted(sessionId, focusedDurationSeconds, startedAt, startedAt, startedAt.plusSeconds(focusedDurationSeconds), status, startedAt, startedAt, deletedAtValue)));
    }

    private record RegisteredUser(UUID userId, String accessToken, String inviteCode) {
    }

    private record InviteResultActions(org.springframework.test.web.servlet.ResultActions delegate) {
        InviteResultActions andExpect(org.springframework.test.web.servlet.ResultMatcher matcher) throws Exception {
            delegate.andExpect(matcher);
            return this;
        }

        UUID andReturnInviteId() throws Exception {
            String response = delegate.andExpect(jsonPath("$.data.id", not(nullValue())))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();
            return UUID.fromString(JsonPath.read(response, "$.data.id"));
        }
    }
}