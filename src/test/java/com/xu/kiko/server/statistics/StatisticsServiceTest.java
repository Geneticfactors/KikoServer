package com.xu.kiko.server.statistics;

import com.xu.kiko.server.common.BusinessException;
import com.xu.kiko.server.focus.FocusSessionEntity;
import com.xu.kiko.server.focus.FocusSessionRepository;
import com.xu.kiko.server.statistics.dto.StatisticsSummaryResponse;
import com.xu.kiko.server.task.TaskRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StatisticsServiceTest {
    private static final ZoneId ZONE = ZoneId.of("UTC");
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-07-15T10:00:00Z"), ZONE);

    @Test
    void summaryCalculatesWeekStatistics() {
        UUID userId = UUID.randomUUID();
        FocusSessionRepository focusSessionRepository = mock(FocusSessionRepository.class);
        TaskRepository taskRepository = mock(TaskRepository.class);
        StatisticsService service = new StatisticsService(focusSessionRepository, taskRepository, CLOCK);
        Instant weekStart = Instant.parse("2026-07-13T00:00:00Z");
        Instant weekEnd = Instant.parse("2026-07-20T00:00:00Z");
        Instant tomorrowStart = Instant.parse("2026-07-16T00:00:00Z");

        FocusSessionEntity tuesdaySession = session("2026-07-14T08:00:00Z", 1_800);
        FocusSessionEntity todaySession = session("2026-07-15T08:00:00Z", 3_000);

        when(focusSessionRepository.findByUserIdAndDeletedAtIsNullAndStatusAndStartedAtGreaterThanEqualAndStartedAtBeforeOrderByStartedAtAsc(
                userId,
                "COMPLETED",
                weekStart,
                weekEnd
        )).thenReturn(List.of(tuesdaySession, todaySession));
        when(focusSessionRepository.findByUserIdAndDeletedAtIsNullAndStatusAndStartedAtBeforeOrderByStartedAtAsc(
                userId,
                "COMPLETED",
                tomorrowStart
        )).thenReturn(List.of(tuesdaySession, todaySession));
        when(taskRepository.countByUserIdAndDeletedAtIsNullAndCreatedAtGreaterThanEqualAndCreatedAtBefore(userId, weekStart, weekEnd))
                .thenReturn(4L);
        when(taskRepository.countByUserIdAndDeletedAtIsNullAndCompletedTrueAndCompletedAtGreaterThanEqualAndCompletedAtBefore(userId, weekStart, weekEnd))
                .thenReturn(3L);

        StatisticsSummaryResponse response = service.summary(userId, "week");

        assertThat(response.period()).isEqualTo("week");
        assertThat(response.totalFocusMinutes()).isEqualTo(80);
        assertThat(response.completedFocusSessions()).isEqualTo(2);
        assertThat(response.createdTasks()).isEqualTo(4);
        assertThat(response.completedTasks()).isEqualTo(3);
        assertThat(response.taskCompletionRate()).isEqualTo(75);
        assertThat(response.streakDays()).isEqualTo(2);
        assertThat(response.dailyFocusMinutes()).hasSize(7);
        assertThat(response.dailyFocusMinutes().get(1).minutes()).isEqualTo(30);
        assertThat(response.dailyFocusMinutes().get(2).minutes()).isEqualTo(50);
    }

    @Test
    void summaryRejectsUnsupportedPeriod() {
        StatisticsService service = new StatisticsService(
                mock(FocusSessionRepository.class),
                mock(TaskRepository.class),
                CLOCK
        );

        assertThatThrownBy(() -> service.summary(UUID.randomUUID(), "quarter"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("period must be one of");
    }

    private FocusSessionEntity session(String startedAt, long focusedDurationSeconds) {
        FocusSessionEntity session = new FocusSessionEntity();
        session.setStartedAt(Instant.parse(startedAt));
        session.setFocusedDurationSeconds(focusedDurationSeconds);
        return session;
    }
}
