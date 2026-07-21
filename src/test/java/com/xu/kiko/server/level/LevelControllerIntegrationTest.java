package com.xu.kiko.server.level;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LevelControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void levelEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/levels/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void uploadingCompletedFocusAndTaskRefreshesCurrentUserLevel() throws Exception {
        String accessToken = register("level-sync@example.com", "Level Sync");
        UUID focusId = UUID.randomUUID();
        UUID taskId = UUID.randomUUID();

        uploadFocusSession(accessToken, focusId, "COMPLETED", 1_500, null)
                .andExpect(status().isOk());
        uploadTask(accessToken, taskId, true, null)
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/levels/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalXp").value(55))
                .andExpect(jsonPath("$.data.level").value(1))
                .andExpect(jsonPath("$.data.currentLevelBaseXp").value(0))
                .andExpect(jsonPath("$.data.nextLevelXp").value(100))
                .andExpect(jsonPath("$.data.progressPercent").value(55));
    }

    @Test
    void cancelledAndDeletedDataDoNotGrantXp() throws Exception {
        String accessToken = register("level-filter@example.com", "Level Filter");
        Instant deletedAt = Instant.parse("2026-07-09T11:00:00Z");

        uploadFocusSession(accessToken, UUID.randomUUID(), "CANCELLED", 1_500, null)
                .andExpect(status().isOk());
        uploadFocusSession(accessToken, UUID.randomUUID(), "COMPLETED", 1_500, deletedAt)
                .andExpect(status().isOk());
        uploadTask(accessToken, UUID.randomUUID(), false, null)
                .andExpect(status().isOk());
        uploadTask(accessToken, UUID.randomUUID(), true, deletedAt)
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/levels/me/recalculate")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalXp").value(0))
                .andExpect(jsonPath("$.data.level").value(1));
    }

    @Test
    void usersOnlyReadTheirOwnLevel() throws Exception {
        String userA = register("level-a@example.com", "Level A");
        String userB = register("level-b@example.com", "Level B");

        uploadFocusSession(userA, UUID.randomUUID(), "COMPLETED", 1_500, null)
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/levels/me")
                        .header("Authorization", "Bearer " + userB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalXp").value(0))
                .andExpect(jsonPath("$.data.level").value(1));
    }

    private String register(String email, String nickname) throws Exception {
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
                .andExpect(jsonPath("$.data.accessToken", not(nullValue())))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(response, "$.data.accessToken");
    }

    private org.springframework.test.web.servlet.ResultActions uploadTask(
            String accessToken,
            UUID taskId,
            boolean completed,
            Instant deletedAt
    ) throws Exception {
        Instant now = Instant.parse("2026-07-09T10:00:00Z");
        String completedAt = completed ? "\"%s\"".formatted(now) : "null";
        String deletedAtValue = deletedAt == null ? "null" : "\"%s\"".formatted(deletedAt);
        return mockMvc.perform(post("/api/v1/tasks/batch")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "tasks": [
                            {
                              "id": "%s",
                              "title": "Task",
                              "note": null,
                              "category": "study",
                              "estimatedPomodoros": 1,
                              "completedPomodoros": %d,
                              "completed": %s,
                              "createdAt": "%s",
                              "completedAt": %s,
                              "updatedAt": "%s",
                              "deletedAt": %s
                            }
                          ]
                        }
                        """.formatted(taskId, completed ? 1 : 0, completed, now, completedAt, now, deletedAtValue)));
    }

    private org.springframework.test.web.servlet.ResultActions uploadFocusSession(
            String accessToken,
            UUID sessionId,
            String status,
            long focusedDurationSeconds,
            Instant deletedAt
    ) throws Exception {
        Instant now = Instant.parse("2026-07-09T10:00:00Z");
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
                        """.formatted(sessionId, focusedDurationSeconds, now, now, now, status, now, now, deletedAtValue)));
    }
}