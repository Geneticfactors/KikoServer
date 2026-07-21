package com.xu.kiko.server.pair;

import com.xu.kiko.server.common.BusinessException;
import com.xu.kiko.server.common.ErrorCode;
import com.xu.kiko.server.focus.FocusSessionEntity;
import com.xu.kiko.server.focus.FocusSessionRepository;
import com.xu.kiko.server.level.UserLevelRepository;
import com.xu.kiko.server.pair.dto.CreatePairInviteRequest;
import com.xu.kiko.server.pair.dto.PairInviteResponse;
import com.xu.kiko.server.pair.dto.PairInvitesResponse;
import com.xu.kiko.server.pair.dto.PairMeResponse;
import com.xu.kiko.server.pair.dto.PairResponse;
import com.xu.kiko.server.pair.dto.PairSummaryResponse;
import com.xu.kiko.server.pair.dto.PairUserResponse;
import com.xu.kiko.server.user.UserEntity;
import com.xu.kiko.server.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PairService {
    private static final String COMPLETED_STATUS = "COMPLETED";
    private static final int INVITE_EXPIRE_DAYS = 7;

    private final PairRepository pairRepository;
    private final PairInviteRepository pairInviteRepository;
    private final UserRepository userRepository;
    private final UserLevelRepository userLevelRepository;
    private final FocusSessionRepository focusSessionRepository;
    private final Clock clock;

    @Autowired
    public PairService(
            PairRepository pairRepository,
            PairInviteRepository pairInviteRepository,
            UserRepository userRepository,
            UserLevelRepository userLevelRepository,
            FocusSessionRepository focusSessionRepository
    ) {
        this(pairRepository, pairInviteRepository, userRepository, userLevelRepository, focusSessionRepository, Clock.systemDefaultZone());
    }

    PairService(
            PairRepository pairRepository,
            PairInviteRepository pairInviteRepository,
            UserRepository userRepository,
            UserLevelRepository userLevelRepository,
            FocusSessionRepository focusSessionRepository,
            Clock clock
    ) {
        this.pairRepository = pairRepository;
        this.pairInviteRepository = pairInviteRepository;
        this.userRepository = userRepository;
        this.userLevelRepository = userLevelRepository;
        this.focusSessionRepository = focusSessionRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PairMeResponse me(UUID currentUserId) {
        UserEntity currentUser = requireUser(currentUserId);
        PairResponse pair = pairRepository.findActiveByUserId(currentUserId)
                .map(activePair -> toPairResponse(activePair, currentUserId))
                .orElse(null);
        return new PairMeResponse(
                currentUser.getInviteCode(),
                pair,
                pairInviteRepository.countByReceiverIdAndStatus(currentUserId, PairInviteStatus.PENDING),
                pairInviteRepository.countBySenderIdAndStatus(currentUserId, PairInviteStatus.PENDING)
        );
    }

    @Transactional
    public PairInviteResponse createInvite(UUID currentUserId, CreatePairInviteRequest request) {
        String inviteCode = request.receiverInviteCode().trim().toUpperCase(Locale.ROOT);
        UserEntity receiver = userRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Invite code not found"));
        if (receiver.getId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Cannot invite yourself");
        }
        ensureNoActivePair(currentUserId);
        ensureNoActivePair(receiver.getId());

        Instant now = Instant.now(clock);
        List<PairInviteEntity> pendingBetween = pairInviteRepository.findPendingBetween(currentUserId, receiver.getId());
        for (PairInviteEntity pending : pendingBetween) {
            if (pending.getExpiresAt().isAfter(now)) {
                return toInviteResponse(pending);
            }
            expireInvite(pending, now);
        }

        PairInviteEntity invite = new PairInviteEntity();
        invite.setId(UUID.randomUUID());
        invite.setSenderId(currentUserId);
        invite.setReceiverId(receiver.getId());
        invite.setStatus(PairInviteStatus.PENDING);
        invite.setCreatedAt(now);
        invite.setExpiresAt(now.plusSeconds(INVITE_EXPIRE_DAYS * 24L * 60L * 60L));
        return toInviteResponse(pairInviteRepository.save(invite));
    }

    @Transactional(readOnly = true)
    public PairInvitesResponse invites(UUID currentUserId) {
        Instant now = Instant.now(clock);
        return new PairInvitesResponse(
                pairInviteRepository.findByReceiverIdAndStatusOrderByCreatedAtDesc(currentUserId, PairInviteStatus.PENDING).stream()
                        .filter(invite -> invite.getExpiresAt().isAfter(now))
                        .map(this::toInviteResponse)
                        .toList(),
                pairInviteRepository.findBySenderIdAndStatusOrderByCreatedAtDesc(currentUserId, PairInviteStatus.PENDING).stream()
                        .filter(invite -> invite.getExpiresAt().isAfter(now))
                        .map(this::toInviteResponse)
                        .toList()
        );
    }

    @Transactional
    public PairInviteResponse accept(UUID currentUserId, UUID inviteId) {
        PairInviteEntity invite = requirePendingInvite(inviteId);
        if (!invite.getReceiverId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        Instant now = Instant.now(clock);
        ensureNotExpired(invite, now);
        ensureNoActivePair(invite.getSenderId());
        ensureNoActivePair(invite.getReceiverId());

        PairEntity pair = new PairEntity();
        pair.setId(UUID.randomUUID());
        pair.setUserAId(invite.getSenderId());
        pair.setUserBId(invite.getReceiverId());
        pair.setStatus(PairStatus.ACTIVE);
        pair.setCreatedAt(now);
        pairRepository.save(pair);

        invite.setStatus(PairInviteStatus.ACCEPTED);
        invite.setRespondedAt(now);
        pairInviteRepository.cancelOtherPendingBetween(invite.getId(), invite.getSenderId(), invite.getReceiverId(), now);
        return toInviteResponse(pairInviteRepository.save(invite));
    }

    @Transactional
    public PairInviteResponse reject(UUID currentUserId, UUID inviteId) {
        PairInviteEntity invite = requirePendingInvite(inviteId);
        if (!invite.getReceiverId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        invite.setStatus(PairInviteStatus.REJECTED);
        invite.setRespondedAt(Instant.now(clock));
        return toInviteResponse(pairInviteRepository.save(invite));
    }

    @Transactional
    public PairInviteResponse cancel(UUID currentUserId, UUID inviteId) {
        PairInviteEntity invite = requirePendingInvite(inviteId);
        if (!invite.getSenderId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        invite.setStatus(PairInviteStatus.CANCELLED);
        invite.setRespondedAt(Instant.now(clock));
        return toInviteResponse(pairInviteRepository.save(invite));
    }

    @Transactional
    public void deleteMe(UUID currentUserId) {
        PairEntity pair = pairRepository.findActiveByUserId(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Active pair not found"));
        pair.setStatus(PairStatus.ENDED);
        pair.setEndedAt(Instant.now(clock));
        pairRepository.save(pair);
    }

    @Transactional(readOnly = true)
    public PairSummaryResponse summary(UUID currentUserId) {
        PairEntity pair = pairRepository.findActiveByUserId(currentUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Active pair not found"));
        UUID partnerId = pair.partnerId(currentUserId);
        ZoneId zone = clock.getZone();
        LocalDate today = LocalDate.now(clock);
        Instant todayStart = today.atStartOfDay(zone).toInstant();
        Instant tomorrowStart = today.plusDays(1).atStartOfDay(zone).toInstant();
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Instant weekStart = monday.atStartOfDay(zone).toInstant();
        Instant weekEnd = monday.plusWeeks(1).atStartOfDay(zone).toInstant();

        long myToday = focusMinutes(currentUserId, max(todayStart, pair.getCreatedAt()), tomorrowStart);
        long partnerToday = focusMinutes(partnerId, max(todayStart, pair.getCreatedAt()), tomorrowStart);
        long weekPair = focusMinutes(currentUserId, max(weekStart, pair.getCreatedAt()), weekEnd)
                + focusMinutes(partnerId, max(weekStart, pair.getCreatedAt()), weekEnd);

        return new PairSummaryResponse(
                toUserResponse(requireUser(partnerId)),
                myToday,
                partnerToday,
                myToday > 0 && partnerToday > 0,
                weekPair,
                pairStreakDays(currentUserId, partnerId, pair, today)
        );
    }

    public java.util.Optional<PairEntity> activePairFor(UUID userId) {
        return pairRepository.findActiveByUserId(userId);
    }

    private PairInviteEntity requirePendingInvite(UUID inviteId) {
        return pairInviteRepository.findById(inviteId)
                .filter(invite -> invite.getStatus() == PairInviteStatus.PENDING)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "Pending invite not found"));
    }

    private void ensureNotExpired(PairInviteEntity invite, Instant now) {
        if (!invite.getExpiresAt().isAfter(now)) {
            expireInvite(invite, now);
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Invite expired");
        }
    }

    private void expireInvite(PairInviteEntity invite, Instant now) {
        invite.setStatus(PairInviteStatus.EXPIRED);
        invite.setRespondedAt(now);
        pairInviteRepository.save(invite);
    }

    private void ensureNoActivePair(UUID userId) {
        if (pairRepository.existsActiveByUserId(userId)) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "User already has an active pair");
        }
    }

    private PairResponse toPairResponse(PairEntity pair, UUID currentUserId) {
        UserEntity partner = requireUser(pair.partnerId(currentUserId));
        return new PairResponse(pair.getId(), pair.getStatus().name(), toUserResponse(partner), pair.getCreatedAt(), pair.getEndedAt());
    }

    private PairInviteResponse toInviteResponse(PairInviteEntity invite) {
        return new PairInviteResponse(
                invite.getId(),
                toUserResponse(requireUser(invite.getSenderId())),
                toUserResponse(requireUser(invite.getReceiverId())),
                invite.getStatus().name(),
                invite.getCreatedAt(),
                invite.getRespondedAt(),
                invite.getExpiresAt()
        );
    }

    private PairUserResponse toUserResponse(UserEntity user) {
        int level = userLevelRepository.findById(user.getId())
                .map(levelEntity -> levelEntity.getLevel())
                .orElse(1);
        return new PairUserResponse(user.getId(), user.getNickname(), user.getInviteCode(), level);
    }

    private UserEntity requireUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "User not found"));
    }

    private long focusMinutes(UUID userId, Instant start, Instant end) {
        if (!start.isBefore(end)) {
            return 0L;
        }
        return focusSessionRepository
                .findByUserIdAndDeletedAtIsNullAndStatusAndStartedAtGreaterThanEqualAndStartedAtBeforeOrderByStartedAtAsc(
                        userId,
                        COMPLETED_STATUS,
                        start,
                        end
                )
                .stream()
                .mapToLong(FocusSessionEntity::getFocusedDurationSeconds)
                .sum() / 60L;
    }

    private int pairStreakDays(UUID currentUserId, UUID partnerId, PairEntity pair, LocalDate today) {
        ZoneId zone = clock.getZone();
        Instant start = pair.getCreatedAt();
        Instant end = today.plusDays(1).atStartOfDay(zone).toInstant();
        Set<LocalDate> myDays = completedDays(currentUserId, start, end, zone);
        Set<LocalDate> partnerDays = completedDays(partnerId, start, end, zone);
        int streak = 0;
        LocalDate pairStartDay = pair.getCreatedAt().atZone(zone).toLocalDate();
        for (LocalDate day = today; !day.isBefore(pairStartDay); day = day.minusDays(1)) {
            if (myDays.contains(day) && partnerDays.contains(day)) {
                streak += 1;
            } else {
                break;
            }
        }
        return streak;
    }

    private Set<LocalDate> completedDays(UUID userId, Instant start, Instant end, ZoneId zone) {
        return focusSessionRepository
                .findByUserIdAndDeletedAtIsNullAndStatusAndStartedAtGreaterThanEqualAndStartedAtBeforeOrderByStartedAtAsc(
                        userId,
                        COMPLETED_STATUS,
                        start,
                        end
                )
                .stream()
                .map(session -> session.getStartedAt().atZone(zone).toLocalDate())
                .collect(Collectors.toSet());
    }

    private Instant max(Instant left, Instant right) {
        return left.isAfter(right) ? left : right;
    }
}