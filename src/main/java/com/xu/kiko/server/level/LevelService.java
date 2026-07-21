package com.xu.kiko.server.level;

import com.xu.kiko.server.focus.FocusSessionEntity;
import com.xu.kiko.server.focus.FocusSessionRepository;
import com.xu.kiko.server.level.dto.UserLevelResponse;
import com.xu.kiko.server.pair.PairEntity;
import com.xu.kiko.server.pair.PairRepository;
import com.xu.kiko.server.task.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 等级业务服务
 * 负责从专注记录和任务数据重算 XP、等级和进度
 */
@Service
public class LevelService {
    private static final String COMPLETED_STATUS = "COMPLETED";
    private static final long SECONDS_PER_MINUTE = 60L;

    private final UserLevelRepository userLevelRepository;
    private final FocusSessionRepository focusSessionRepository;
    private final TaskRepository taskRepository;
    private final PairRepository pairRepository;
    private final Clock clock;

    @Autowired
    public LevelService(
            UserLevelRepository userLevelRepository,
            FocusSessionRepository focusSessionRepository,
            TaskRepository taskRepository,
            PairRepository pairRepository
    ) {
        this(userLevelRepository, focusSessionRepository, taskRepository, pairRepository, Clock.systemDefaultZone());
    }

    LevelService(
            UserLevelRepository userLevelRepository,
            FocusSessionRepository focusSessionRepository,
            TaskRepository taskRepository,
            Clock clock
    ) {
        this(userLevelRepository, focusSessionRepository, taskRepository, null, clock);
    }

    LevelService(
            UserLevelRepository userLevelRepository,
            FocusSessionRepository focusSessionRepository,
            TaskRepository taskRepository,
            PairRepository pairRepository,
            Clock clock
    ) {
        this.userLevelRepository = userLevelRepository;
        this.focusSessionRepository = focusSessionRepository;
        this.taskRepository = taskRepository;
        this.pairRepository = pairRepository;
        this.clock = clock;
    }

    /**
     * 获取当前等级，没有持久化记录时即时重算
     */
    @Transactional
    public UserLevelResponse me(UUID userId) {
        return userLevelRepository.findById(userId)
                .map(this::toResponse)
                .orElseGet(() -> recalculate(userId));
    }

    /**
     * 从明细数据强制重算等级并保存
     */
    @Transactional
    public UserLevelResponse recalculate(UUID userId) {
        List<FocusSessionEntity> completedSessions = focusSessionRepository
                .findByUserIdAndDeletedAtIsNullAndStatusOrderByStartedAtAsc(userId, COMPLETED_STATUS);
        long focusXp = completedSessions.stream()
                .mapToLong(FocusSessionEntity::getFocusedDurationSeconds)
                .sum() / SECONDS_PER_MINUTE * XpRule.XP_PER_FOCUS_MINUTE;
        long taskXp = taskRepository.countByUserIdAndDeletedAtIsNullAndCompletedTrue(userId)
                * XpRule.XP_PER_COMPLETED_TASK;
        long streakXp = XpRule.streakBonusXp(longestStreakDays(completedSessions));
        long pairBonusXp = pairBonusXp(userId, completedSessions);
        long totalXp = focusXp + taskXp + streakXp + pairBonusXp;
        XpRule.LevelProgress progress = XpRule.progressFor(totalXp);

        UserLevelEntity entity = userLevelRepository.findById(userId)
                .orElseGet(UserLevelEntity::new);
        entity.setUserId(userId);
        entity.setTotalXp(totalXp);
        entity.setLevel(progress.level());
        entity.setUpdatedAt(Instant.now(clock));

        return toResponse(userLevelRepository.save(entity));
    }

    private long pairBonusXp(UUID userId, List<FocusSessionEntity> completedSessions) {
        if (pairRepository == null) {
            return 0L;
        }
        ZoneId zone = clock.getZone();
        long bonusXp = 0L;
        List<PairEntity> pairs = pairRepository.findAllByUserIdOrderByCreatedAtAsc(userId);
        for (PairEntity pair : pairs) {
            UUID partnerId = pair.partnerId(userId);
            Instant pairEnd = pair.getEndedAt() == null ? Instant.now(clock) : pair.getEndedAt();
            List<FocusSessionEntity> partnerSessions = focusSessionRepository
                    .findByUserIdAndDeletedAtIsNullAndStatusAndStartedAtGreaterThanEqualAndStartedAtBeforeOrderByStartedAtAsc(
                            partnerId,
                            COMPLETED_STATUS,
                            pair.getCreatedAt(),
                            pairEnd
                    );
            Set<LocalDate> partnerDays = partnerSessions.stream()
                    .map(session -> session.getStartedAt().atZone(zone).toLocalDate())
                    .collect(java.util.stream.Collectors.toSet());
            Set<LocalDate> rewardedDays = new HashSet<>();
            for (FocusSessionEntity session : completedSessions) {
                if (session.getStartedAt().isBefore(pair.getCreatedAt()) || !session.getStartedAt().isBefore(pairEnd)) {
                    continue;
                }
                LocalDate day = session.getStartedAt().atZone(zone).toLocalDate();
                if (partnerDays.contains(day)) {
                    rewardedDays.add(day);
                }
            }
            for (LocalDate day : rewardedDays) {
                Instant dayStart = day.atStartOfDay(zone).toInstant();
                Instant dayEnd = day.plusDays(1).atStartOfDay(zone).toInstant();
                bonusXp += completedSessions.stream()
                        .filter(session -> !session.getStartedAt().isBefore(pair.getCreatedAt()))
                        .filter(session -> session.getStartedAt().isBefore(pairEnd))
                        .filter(session -> !session.getStartedAt().isBefore(dayStart) && session.getStartedAt().isBefore(dayEnd))
                        .mapToLong(FocusSessionEntity::getFocusedDurationSeconds)
                        .sum() / SECONDS_PER_MINUTE * XpRule.XP_PER_FOCUS_MINUTE;
            }
        }
        return bonusXp;
    }

    private int longestStreakDays(List<FocusSessionEntity> sessions) {
        ZoneId zone = clock.getZone();
        List<LocalDate> days = sessions.stream()
                .map(session -> session.getStartedAt().atZone(zone).toLocalDate())
                .distinct()
                .sorted(Comparator.naturalOrder())
                .toList();
        int longest = 0;
        int current = 0;
        LocalDate previous = null;
        for (LocalDate day : days) {
            if (previous != null && day.equals(previous.plusDays(1))) {
                current += 1;
            } else {
                current = 1;
            }
            longest = Math.max(longest, current);
            previous = day;
        }
        return longest;
    }

    private UserLevelResponse toResponse(UserLevelEntity entity) {
        XpRule.LevelProgress progress = XpRule.progressFor(entity.getTotalXp());
        return new UserLevelResponse(
                entity.getTotalXp(),
                progress.level(),
                progress.currentLevelBaseXp(),
                progress.nextLevelXp(),
                progress.progressPercent()
        );
    }
}
