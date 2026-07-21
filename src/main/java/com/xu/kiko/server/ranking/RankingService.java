package com.xu.kiko.server.ranking;

import com.xu.kiko.server.level.LevelService;
import com.xu.kiko.server.ranking.dto.RankingItemResponse;
import com.xu.kiko.server.ranking.dto.RankingResponse;
import com.xu.kiko.server.user.UserEntity;
import com.xu.kiko.server.user.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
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
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 排行榜服务
 * 实时聚合专注榜并读取 XP 榜，计算当前用户真实排名
 */
@Service
public class RankingService {
    private static final String COMPLETED_STATUS = "COMPLETED";
    private static final int DEFAULT_LIMIT = 50;
    private static final int MAX_LIMIT = 100;
    private static final String XP_PERIOD = "all";

    private final EntityManager entityManager;
    private final UserRepository userRepository;
    private final LevelService levelService;
    private final Clock clock;

    @Autowired
    public RankingService(
            EntityManager entityManager,
            UserRepository userRepository,
            LevelService levelService
    ) {
        this(entityManager, userRepository, levelService, Clock.systemDefaultZone());
    }

    RankingService(
            EntityManager entityManager,
            UserRepository userRepository,
            LevelService levelService,
            Clock clock
    ) {
        this.entityManager = entityManager;
        this.userRepository = userRepository;
        this.levelService = levelService;
        this.clock = clock;
    }

    /**
     * 获取专注排行榜
     */
    @Transactional(readOnly = true)
    public RankingResponse focus(UUID currentUserId, String rawPeriod, Integer rawLimit) {
        RankingPeriod period = RankingPeriod.from(rawPeriod);
        TimeRange range = rangeFor(period);
        List<RankingRow> rows = focusRows(range);
        if (rows.stream().noneMatch(row -> row.userId().equals(currentUserId))) {
            rows = new ArrayList<>(rows);
            rows.add(currentUserZeroFocusRow(currentUserId));
        }
        return toResponse(period.value(), currentUserId, rows, rawLimit);
    }

    /**
     * 获取 XP 排行榜
     */
    @Transactional
    public RankingResponse xp(UUID currentUserId, Integer rawLimit) {
        levelService.me(currentUserId);
        return toResponse(XP_PERIOD, currentUserId, xpRows(), rawLimit);
    }

    private RankingResponse toResponse(
            String period,
            UUID currentUserId,
            List<RankingRow> rows,
            Integer rawLimit
    ) {
        List<RankingItemResponse> rankedItems = new ArrayList<>();
        int myRank = rows.size() + 1;
        for (int index = 0; index < rows.size(); index++) {
            RankingRow row = rows.get(index);
            int rank = index + 1;
            if (row.userId().equals(currentUserId)) {
                myRank = rank;
            }
            rankedItems.add(new RankingItemResponse(
                    rank,
                    row.userId(),
                    row.nickname(),
                    row.level(),
                    row.value()
            ));
        }
        int limit = normalizeLimit(rawLimit);
        return new RankingResponse(
                period,
                myRank,
                rankedItems.stream().limit(limit).toList()
        );
    }

    private int normalizeLimit(Integer rawLimit) {
        if (rawLimit == null) {
            return DEFAULT_LIMIT;
        }
        return Math.min(Math.max(rawLimit, 1), MAX_LIMIT);
    }

    private List<RankingRow> focusRows(TimeRange range) {
        Query query = entityManager.createNativeQuery("""
                select u.id, u.nickname, coalesce(ul.level, 1) as level,
                       floor(sum(fs.focused_duration_seconds) / 60) as ranking_value
                from focus_sessions fs
                join users u on u.id = fs.user_id
                left join user_levels ul on ul.user_id = u.id
                where fs.status = :status
                  and fs.deleted_at is null
                  and fs.started_at >= :start
                  and fs.started_at < :end
                group by u.id, u.nickname, u.created_at, ul.level
                order by ranking_value desc, u.created_at asc, u.id asc
                """);
        query.setParameter("status", COMPLETED_STATUS);
        query.setParameter("start", range.start());
        query.setParameter("end", range.end());
        return toRows(query.getResultList());
    }

    private List<RankingRow> xpRows() {
        Query query = entityManager.createNativeQuery("""
                select u.id, u.nickname, ul.level, ul.total_xp as ranking_value
                from user_levels ul
                join users u on u.id = ul.user_id
                order by ul.total_xp desc, ul.level desc, u.id asc
                """);
        return toRows(query.getResultList());
    }

    private RankingRow currentUserZeroFocusRow(UUID currentUserId) {
        UserEntity user = userRepository.findById(currentUserId).orElseThrow();
        Object level = entityManager.createNativeQuery("""
                select coalesce(max(level), 1)
                from user_levels
                where user_id = :userId
                """)
                .setParameter("userId", currentUserId)
                .getSingleResult();
        return new RankingRow(
                currentUserId,
                user.getNickname(),
                toInt(level),
                0L
        );
    }

    private List<RankingRow> toRows(List<?> rawRows) {
        return rawRows.stream()
                .map(row -> (Object[]) row)
                .map(row -> new RankingRow(
                        toUuid(row[0]),
                        (String) row[1],
                        toInt(row[2]),
                        toLong(row[3])
                ))
                .toList();
    }

    private UUID toUuid(Object value) {
        if (value instanceof UUID uuid) {
            return uuid;
        }
        if (value instanceof byte[] bytes && bytes.length == 16) {
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            return new UUID(buffer.getLong(), buffer.getLong());
        }
        return UUID.fromString(value.toString());
    }

    private int toInt(Object value) {
        return ((Number) value).intValue();
    }

    private long toLong(Object value) {
        return ((Number) value).longValue();
    }

    private TimeRange rangeFor(RankingPeriod period) {
        ZoneId zone = clock.getZone();
        LocalDate today = LocalDate.now(clock);
        LocalDate startDate = switch (period) {
            case WEEK -> today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTH -> today.withDayOfMonth(1);
        };
        LocalDate endDate = switch (period) {
            case WEEK -> startDate.plusWeeks(1);
            case MONTH -> startDate.plusMonths(1);
        };
        ZonedDateTime start = startDate.atStartOfDay(zone);
        ZonedDateTime end = endDate.atStartOfDay(zone);
        return new TimeRange(start.toInstant(), end.toInstant());
    }

    private record TimeRange(Instant start, Instant end) {
    }

    private record RankingRow(UUID userId, String nickname, int level, long value) {
    }
}