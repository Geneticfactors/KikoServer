package com.xu.kiko.server.level;

import com.xu.kiko.server.focus.FocusSessionEntity;
import com.xu.kiko.server.focus.FocusSessionRepository;
import com.xu.kiko.server.level.dto.UserLevelResponse;
import com.xu.kiko.server.task.TaskRepository;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LevelServiceTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-07-20T00:00:00Z"), ZoneId.of("UTC"));

    @Test
    void recalculateUsesCompletedFocusCompletedTasksAndLongestStreak() {
        UUID userId = UUID.randomUUID();
        UserLevelRepository userLevelRepository = mock(UserLevelRepository.class);
        FocusSessionRepository focusSessionRepository = mock(FocusSessionRepository.class);
        TaskRepository taskRepository = mock(TaskRepository.class);
        LevelService service = new LevelService(userLevelRepository, focusSessionRepository, taskRepository, CLOCK);

        when(userLevelRepository.findById(userId)).thenReturn(Optional.empty());
        when(userLevelRepository.save(any(UserLevelEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(focusSessionRepository.findByUserIdAndDeletedAtIsNullAndStatusOrderByStartedAtAsc(userId, "COMPLETED"))
                .thenReturn(List.of(
                        session("2026-07-01T08:00:00Z", 1_500),
                        session("2026-07-02T08:00:00Z", 1_800),
                        session("2026-07-02T12:00:00Z", 600),
                        session("2026-07-04T08:00:00Z", 3_000)
                ));
        when(taskRepository.countByUserIdAndDeletedAtIsNullAndCompletedTrue(userId)).thenReturn(2L);

        UserLevelResponse response = service.recalculate(userId);

        assertThat(response.totalXp()).isEqualTo(175);
        assertThat(response.level()).isEqualTo(2);
        assertThat(response.currentLevelBaseXp()).isEqualTo(100);
        assertThat(response.nextLevelXp()).isEqualTo(250);
        assertThat(response.progressPercent()).isEqualTo(50);
    }

    @Test
    void recalculateIsRepeatableAndDoesNotAccumulateExistingXp() {
        UUID userId = UUID.randomUUID();
        UserLevelRepository userLevelRepository = mock(UserLevelRepository.class);
        FocusSessionRepository focusSessionRepository = mock(FocusSessionRepository.class);
        TaskRepository taskRepository = mock(TaskRepository.class);
        LevelService service = new LevelService(userLevelRepository, focusSessionRepository, taskRepository, CLOCK);
        UserLevelEntity existing = new UserLevelEntity();
        existing.setUserId(userId);
        existing.setTotalXp(999);
        existing.setLevel(6);
        existing.setUpdatedAt(Instant.parse("2026-07-01T00:00:00Z"));

        when(userLevelRepository.findById(userId)).thenReturn(Optional.of(existing));
        when(userLevelRepository.save(any(UserLevelEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(focusSessionRepository.findByUserIdAndDeletedAtIsNullAndStatusOrderByStartedAtAsc(userId, "COMPLETED"))
                .thenReturn(List.of(session("2026-07-01T08:00:00Z", 1_500)));
        when(taskRepository.countByUserIdAndDeletedAtIsNullAndCompletedTrue(userId)).thenReturn(1L);

        UserLevelResponse first = service.recalculate(userId);
        UserLevelResponse second = service.recalculate(userId);

        assertThat(first.totalXp()).isEqualTo(55);
        assertThat(second.totalXp()).isEqualTo(55);
    }

    @Test
    void meRecalculatesWhenNoPersistedLevelExists() {
        UUID userId = UUID.randomUUID();
        UserLevelRepository userLevelRepository = mock(UserLevelRepository.class);
        FocusSessionRepository focusSessionRepository = mock(FocusSessionRepository.class);
        TaskRepository taskRepository = mock(TaskRepository.class);
        LevelService service = new LevelService(userLevelRepository, focusSessionRepository, taskRepository, CLOCK);

        when(userLevelRepository.findById(userId)).thenReturn(Optional.empty());
        when(userLevelRepository.save(any(UserLevelEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(focusSessionRepository.findByUserIdAndDeletedAtIsNullAndStatusOrderByStartedAtAsc(userId, "COMPLETED"))
                .thenReturn(List.of());
        when(taskRepository.countByUserIdAndDeletedAtIsNullAndCompletedTrue(userId)).thenReturn(0L);

        UserLevelResponse response = service.me(userId);

        assertThat(response.totalXp()).isZero();
        assertThat(response.level()).isEqualTo(1);
    }

    private FocusSessionEntity session(String startedAt, long focusedDurationSeconds) {
        FocusSessionEntity session = new FocusSessionEntity();
        session.setStartedAt(Instant.parse(startedAt));
        session.setFocusedDurationSeconds(focusedDurationSeconds);
        return session;
    }
}