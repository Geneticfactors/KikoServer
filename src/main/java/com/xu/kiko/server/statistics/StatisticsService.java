package com.xu.kiko.server.statistics;

import com.xu.kiko.server.focus.FocusSessionEntity;
import com.xu.kiko.server.focus.FocusSessionRepository;
import com.xu.kiko.server.statistics.dto.DailyFocusMinutesResponse;
import com.xu.kiko.server.statistics.dto.StatisticsSummaryResponse;
import com.xu.kiko.server.task.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 统计业务服务
 * 基于专注记录和任务数据计算用户统计汇总
 */
@Service
public class StatisticsService {
    private static final String COMPLETED_STATUS = "COMPLETED";
    private static final long SECONDS_PER_MINUTE = 60L;

    private final FocusSessionRepository focusSessionRepository;
    private final TaskRepository taskRepository;
    private final Clock clock;

    @Autowired
    public StatisticsService(FocusSessionRepository focusSessionRepository, TaskRepository taskRepository) {
        this(focusSessionRepository, taskRepository, Clock.systemDefaultZone());
    }

    StatisticsService(FocusSessionRepository focusSessionRepository, TaskRepository taskRepository, Clock clock) {
        this.focusSessionRepository = focusSessionRepository;
        this.taskRepository = taskRepository;
        this.clock = clock;
    }

    /**
     * 获取当前用户指定周期的统计汇总
     *
     * @param userId 当前用户 ID
     * @param rawPeriod 周期查询参数
     * @return 统计汇总
     */
    @Transactional(readOnly = true)
    public StatisticsSummaryResponse summary(UUID userId, String rawPeriod) {
        StatisticsPeriod period = StatisticsPeriod.from(rawPeriod);
        TimeRange range = rangeFor(period);

        List<FocusSessionEntity> sessions = focusSessionRepository
                .findByUserIdAndDeletedAtIsNullAndStatusAndStartedAtGreaterThanEqualAndStartedAtBeforeOrderByStartedAtAsc(
                        userId,
                        COMPLETED_STATUS,
                        range.start(),
                        range.end()
                );

        long totalFocusMinutes = sessions.stream()
                .mapToLong(FocusSessionEntity::getFocusedDurationSeconds)
                .sum() / SECONDS_PER_MINUTE;
        long completedFocusSessions = sessions.size();
        long createdTasks = taskRepository.countByUserIdAndDeletedAtIsNullAndCreatedAtGreaterThanEqualAndCreatedAtBefore(
                userId,
                range.start(),
                range.end()
        );
        long completedTasks = taskRepository.countByUserIdAndDeletedAtIsNullAndCompletedTrueAndCompletedAtGreaterThanEqualAndCompletedAtBefore(
                userId,
                range.start(),
                range.end()
        );

        return new StatisticsSummaryResponse(
                period.value(),
                totalFocusMinutes,
                completedFocusSessions,
                completedTasks,
                createdTasks,
                completionRate(createdTasks, completedTasks),
                streakDays(userId),
                dailyFocusMinutes(range, sessions)
        );
    }

    private int completionRate(long createdTasks, long completedTasks) {
        if (createdTasks == 0) {
            return 0;
        }
        return (int) Math.round((completedTasks * 100.0) / createdTasks);
    }

    private int streakDays(UUID userId) {
        ZoneId zone = clock.getZone();
        LocalDate today = LocalDate.now(clock);
        Instant tomorrowStart = today.plusDays(1).atStartOfDay(zone).toInstant();
        List<FocusSessionEntity> sessions = focusSessionRepository
                .findByUserIdAndDeletedAtIsNullAndStatusAndStartedAtBeforeOrderByStartedAtAsc(
                        userId,
                        COMPLETED_STATUS,
                        tomorrowStart
                );
        Map<LocalDate, Boolean> focusedDays = new LinkedHashMap<>();
        for (FocusSessionEntity session : sessions) {
            LocalDate day = session.getStartedAt().atZone(zone).toLocalDate();
            focusedDays.put(day, true);
        }

        int streak = 0;
        LocalDate day = today;
        while (focusedDays.containsKey(day)) {
            streak += 1;
            day = day.minusDays(1);
        }
        return streak;
    }

    private List<DailyFocusMinutesResponse> dailyFocusMinutes(TimeRange range, List<FocusSessionEntity> sessions) {
        ZoneId zone = clock.getZone();
        Map<LocalDate, Long> minutesByDay = new LinkedHashMap<>();
        LocalDate day = range.start().atZone(zone).toLocalDate();
        LocalDate endDay = range.end().atZone(zone).toLocalDate();
        while (day.isBefore(endDay)) {
            minutesByDay.put(day, 0L);
            day = day.plusDays(1);
        }

        for (FocusSessionEntity session : sessions) {
            LocalDate sessionDay = session.getStartedAt().atZone(zone).toLocalDate();
            long minutes = session.getFocusedDurationSeconds() / SECONDS_PER_MINUTE;
            minutesByDay.computeIfPresent(sessionDay, (ignored, current) -> current + minutes);
        }

        return minutesByDay.entrySet()
                .stream()
                .map(entry -> new DailyFocusMinutesResponse(entry.getKey(), entry.getValue()))
                .toList();
    }

    private TimeRange rangeFor(StatisticsPeriod period) {
        ZoneId zone = clock.getZone();
        LocalDate today = LocalDate.now(clock);
        LocalDate startDate = switch (period) {
            case TODAY -> today;
            case WEEK -> today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTH -> today.withDayOfMonth(1);
            case YEAR -> today.withDayOfYear(1);
        };
        LocalDate endDate = switch (period) {
            case TODAY -> startDate.plusDays(1);
            case WEEK -> startDate.plusWeeks(1);
            case MONTH -> startDate.plusMonths(1);
            case YEAR -> startDate.plusYears(1);
        };

        ZonedDateTime start = startDate.atStartOfDay(zone);
        ZonedDateTime end = endDate.atStartOfDay(zone);
        return new TimeRange(start.toInstant(), end.toInstant());
    }

    private record TimeRange(Instant start, Instant end) {
    }
}
