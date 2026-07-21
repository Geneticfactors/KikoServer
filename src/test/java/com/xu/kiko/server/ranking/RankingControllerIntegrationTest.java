package com.xu.kiko.server.ranking;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class RankingControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void rankingEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/rankings/focus"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));

        mockMvc.perform(get("/api/v1/rankings/xp"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
    }

    @Test
    void focusRankingSortsAndFiltersWeekData() throws Exception {
        String a = register("ranking-focus-a@example.com", "Focus A");
        String b = register("ranking-focus-b@example.com", "Focus B");
        String c = register("ranking-focus-c@example.com", "Focus C");
        Instant thisWeek = thisWeekDay(1);
        Instant previousWeek = thisWeek.minusSeconds(7L * 24L * 60L * 60L);

        uploadFocusSession(a, UUID.randomUUID(), "COMPLETED", 3_600, thisWeek, null)
                .andExpect(status().isOk());
        uploadFocusSession(b, UUID.randomUUID(), "COMPLETED", 7_200, thisWeek, null)
                .andExpect(status().isOk());
        uploadFocusSession(c, UUID.randomUUID(), "CANCELLED", 9_000, thisWeek, null)
                .andExpect(status().isOk());
        uploadFocusSession(c, UUID.randomUUID(), "COMPLETED", 9_000, thisWeek, thisWeek.plusSeconds(60))
                .andExpect(status().isOk());
        uploadFocusSession(a, UUID.randomUUID(), "COMPLETED", 9_000, previousWeek, null)
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/rankings/focus?period=week&limit=2")
                        .header("Authorization", "Bearer " + a))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.period").value("week"))
                .andExpect(jsonPath("$.data.myRank").value(2))
                .andExpect(jsonPath("$.data.items", hasSize(2)))
                .andExpect(jsonPath("$.data.items[0].nickname").value("Focus B"))
                .andExpect(jsonPath("$.data.items[0].value").value(120))
                .andExpect(jsonPath("$.data.items[1].nickname").value("Focus A"))
                .andExpect(jsonPath("$.data.items[1].value").value(60));
    }

    @Test
    void focusRankingSupportsMonthAndCurrentUserOutsideLimit() throws Exception {
        String a = register("ranking-month-a@example.com", "Month A");
        String b = register("ranking-month-b@example.com", "Month B");
        String c = register("ranking-month-c@example.com", "Month C");
        Instant thisMonth = thisMonthDay(2);
        Instant previousMonth = thisMonth.minusSeconds(35L * 24L * 60L * 60L);

        uploadFocusSession(a, UUID.randomUUID(), "COMPLETED", 6_000, thisMonth, null)
                .andExpect(status().isOk());
        uploadFocusSession(b, UUID.randomUUID(), "COMPLETED", 3_000, thisMonth, null)
                .andExpect(status().isOk());
        uploadFocusSession(c, UUID.randomUUID(), "COMPLETED", 9_000, previousMonth, null)
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/rankings/focus?period=month&limit=1")
                        .header("Authorization", "Bearer " + b))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.period").value("month"))
                .andExpect(jsonPath("$.data.myRank").value(2))
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.items[0].nickname").value("Month A"));
    }

    @Test
    void xpRankingSortsByTotalXpAndExposesLevel() throws Exception {
        String a = register("ranking-xp-a@example.com", "XP A");
        String b = register("ranking-xp-b@example.com", "XP B");
        String c = register("ranking-xp-c@example.com", "XP C");
        Instant now = thisWeekDay(1);

        uploadTask(a, UUID.randomUUID(), true, now).andExpect(status().isOk());
        uploadTask(a, UUID.randomUUID(), true, now).andExpect(status().isOk());
        uploadFocusSession(a, UUID.randomUUID(), "COMPLETED", 3_600, now, null).andExpect(status().isOk());
        uploadFocusSession(b, UUID.randomUUID(), "COMPLETED", 1_500, now, null).andExpect(status().isOk());
        uploadTask(c, UUID.randomUUID(), true, now).andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/rankings/xp?limit=2")
                        .header("Authorization", "Bearer " + c))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.period").value("all"))
                .andExpect(jsonPath("$.data.myRank").value(3))
                .andExpect(jsonPath("$.data.items", hasSize(2)))
                .andExpect(jsonPath("$.data.items[0].nickname").value("XP A"))
                .andExpect(jsonPath("$.data.items[0].value").value(110))
                .andExpect(jsonPath("$.data.items[0].level").value(2));
    }

    @Test
    void xpRankingRecalculatesCurrentUserWithoutExistingLevel() throws Exception {
        String accessToken = register("ranking-xp-empty@example.com", "XP Empty");

        mockMvc.perform(get("/api/v1/rankings/xp?limit=999")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.period").value("all"))
                .andExpect(jsonPath("$.data.myRank", not(nullValue())));
    }

    @Test
    void invalidFocusPeriodReturnsInvalidRequest() throws Exception {
        String accessToken = register("ranking-invalid@example.com", "Ranking Invalid");

        mockMvc.perform(get("/api/v1/rankings/focus?period=year")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_REQUEST"));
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
            Instant createdAt
    ) throws Exception {
        String completedAt = completed ? "\"%s\"".formatted(createdAt) : "null";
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
                              "deletedAt": null
                            }
                          ]
                        }
                        """.formatted(taskId, completed ? 1 : 0, completed, createdAt, completedAt, createdAt)));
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

    private Instant thisWeekDay(int plusDaysFromMonday) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate monday = LocalDate.now(zone)
                .with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        return monday.plusDays(plusDaysFromMonday).atTime(10, 0).atZone(zone).toInstant();
    }

    private Instant thisMonthDay(int dayOfMonth) {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate day = LocalDate.now(zone).withDayOfMonth(dayOfMonth);
        return day.atTime(10, 0).atZone(zone).toInstant();
    }
}