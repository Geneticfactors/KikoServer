package com.xu.kiko.server;

import com.jayway.jsonpath.JsonPath;
import com.xu.kiko.server.user.UserRepository;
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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class KikoServerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    void contextLoads() {
    }

    @Test
    void healthReturnsUnifiedResponse() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ok"))
                .andExpect(jsonPath("$.error").value(nullValue()));
    }

    @Test
    void registerLoginRefreshLogoutAndMeWork() throws Exception {
        AuthTokens registered = register("kiko-auth@example.com", "Kiko");

        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + registered.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("kiko-auth@example.com"));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nickname": "Kiko",
                                  "email": "kiko-auth@example.com",
                                  "password": "password123"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("EMAIL_ALREADY_REGISTERED"));

        String passwordHash = userRepository.findByEmail("kiko-auth@example.com")
                .orElseThrow()
                .getPasswordHash();
        assertNotEquals("password123", passwordHash);

        AuthTokens loggedIn = login("kiko-auth@example.com");
        AuthTokens refreshed = refresh(loggedIn.refreshToken());

        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + refreshed.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshBody(refreshed.refreshToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.error").value(nullValue()));

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshBody(refreshed.refreshToken())))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("INVALID_REFRESH_TOKEN"));
    }

    @Test
    void taskBatchDoesNotAllowCrossUserOverwriteById() throws Exception {
        AuthTokens userA = register("task-a@example.com", "Task A");
        AuthTokens userB = register("task-b@example.com", "Task B");
        UUID taskId = UUID.randomUUID();

        uploadTask(userA.accessToken(), taskId, "A task")
                .andExpect(status().isOk());

        uploadTask(userB.accessToken(), taskId, "B overwrite")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("FORBIDDEN"));

        mockMvc.perform(get("/api/v1/tasks/changes")
                        .header("Authorization", "Bearer " + userA.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].title").value("A task"));
    }

    @Test
    void focusBatchDoesNotAllowCrossUserOverwriteById() throws Exception {
        AuthTokens userA = register("focus-a@example.com", "Focus A");
        AuthTokens userB = register("focus-b@example.com", "Focus B");
        UUID sessionId = UUID.randomUUID();

        uploadFocusSession(userA.accessToken(), sessionId, "COMPLETED")
                .andExpect(status().isOk());

        uploadFocusSession(userB.accessToken(), sessionId, "CANCELLED")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("FORBIDDEN"));

        mockMvc.perform(get("/api/v1/focus-sessions/changes")
                        .header("Authorization", "Bearer " + userA.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].status").value("COMPLETED"));
    }

    private AuthTokens register(String email, String nickname) throws Exception {
        String body = """
                {
                  "nickname": "%s",
                  "email": "%s",
                  "password": "password123"
                }
                """.formatted(nickname, email);

        String response = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken", not(nullValue())))
                .andExpect(jsonPath("$.data.refreshToken", not(nullValue())))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return tokensFrom(response);
    }

    private AuthTokens login(String email) throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "%s",
                                  "password": "password123"
                                }
                                """.formatted(email)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return tokensFrom(response);
    }

    private AuthTokens refresh(String refreshToken) throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(refreshBody(refreshToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken", not(nullValue())))
                .andExpect(jsonPath("$.data.refreshToken", not(nullValue())))
                .andReturn()
                .getResponse()
                .getContentAsString();

        return tokensFrom(response);
    }

    private org.springframework.test.web.servlet.ResultActions uploadTask(String accessToken, UUID taskId, String title) throws Exception {
        Instant now = Instant.parse("2026-07-09T10:00:00Z");
        return mockMvc.perform(post("/api/v1/tasks/batch")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "tasks": [
                            {
                              "id": "%s",
                              "title": "%s",
                              "note": null,
                              "category": "study",
                              "estimatedPomodoros": 1,
                              "completedPomodoros": 0,
                              "completed": false,
                              "createdAt": "%s",
                              "completedAt": null,
                              "updatedAt": "%s",
                              "deletedAt": null
                            }
                          ]
                        }
                        """.formatted(taskId, title, now, now)));
    }

    private org.springframework.test.web.servlet.ResultActions uploadFocusSession(String accessToken, UUID sessionId, String status) throws Exception {
        Instant now = Instant.parse("2026-07-09T10:00:00Z");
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
                              "focusedDurationSeconds": 1500,
                              "startedAt": "%s",
                              "lastStartedAt": "%s",
                              "endedAt": "%s",
                              "status": "%s",
                              "createdAt": "%s",
                              "updatedAt": "%s",
                              "deletedAt": null
                            }
                          ]
                        }
                        """.formatted(sessionId, now, now, now, status, now, now)));
    }

    private String refreshBody(String refreshToken) {
        return """
                {
                  "refreshToken": "%s"
                }
                """.formatted(refreshToken);
    }

    private AuthTokens tokensFrom(String response) throws Exception {
        return new AuthTokens(
                JsonPath.read(response, "$.data.accessToken"),
                JsonPath.read(response, "$.data.refreshToken")
        );
    }

    private record AuthTokens(String accessToken, String refreshToken) {
    }
}
