package com.xu.kiko.server.focus;

import com.xu.kiko.server.common.BusinessException;
import com.xu.kiko.server.common.ErrorCode;
import com.xu.kiko.server.focus.dto.FocusSessionRequest;
import com.xu.kiko.server.focus.dto.FocusSessionResponse;
import com.xu.kiko.server.level.LevelService;
import com.xu.kiko.server.pair.PairRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * 专注记录同步业务服务
 * 负责专注记录批量上传、幂等保存和增量拉取
 */
@Service
public class FocusSessionService {
    // 专注记录仓库
    private final FocusSessionRepository focusSessionRepository;

    // 等级服务，用于专注记录同步成功后刷新 XP
    private final LevelService levelService;

    // 结对仓库，用于刷新当前 active 伙伴等级
    private final PairRepository pairRepository;

    public FocusSessionService(
            FocusSessionRepository focusSessionRepository,
            LevelService levelService,
            PairRepository pairRepository
    ) {
        this.focusSessionRepository = focusSessionRepository;
        this.levelService = levelService;
        this.pairRepository = pairRepository;
    }

    /**
     * 批量保存专注记录
     *
     * @param userId 当前用户 ID
     * @param requests 上传专注记录列表
     * @return 保存后的专注记录列表
     */
    @Transactional
    public List<FocusSessionResponse> saveBatch(UUID userId, List<FocusSessionRequest> requests) {
        List<FocusSessionResponse> responses = requests.stream()
                .map(request -> saveOne(userId, request))
                .map(FocusSessionResponse::from)
                .toList();
        focusSessionRepository.flush();
        levelService.recalculate(userId);
        pairRepository.findActiveByUserId(userId)
                .ifPresent(pair -> levelService.recalculate(pair.partnerId(userId)));
        return responses;
    }

    /**
     * 拉取专注记录变更
     *
     * @param userId 当前用户 ID
     * @param since 起始更新时间，为 null 时返回全部记录
     * @return 专注记录变更列表
     */
    @Transactional(readOnly = true)
    public List<FocusSessionResponse> changes(UUID userId, Instant since) {
        List<FocusSessionEntity> sessions = since == null
                ? focusSessionRepository.findByUserIdOrderByUpdatedAtAsc(userId)
                : focusSessionRepository.findByUserIdAndUpdatedAtAfterOrderByUpdatedAtAsc(userId, since);

        return sessions.stream().map(FocusSessionResponse::from).toList();
    }

    /**
     * 保存单条专注记录
     * 使用记录 ID 和用户 ID 实现用户隔离下的幂等 upsert
     */
    private FocusSessionEntity saveOne(UUID userId, FocusSessionRequest request) {
        FocusSessionEntity session = focusSessionRepository.findByIdAndUserId(request.id(), userId)
                .orElseGet(FocusSessionEntity::new);

        if (session.getId() == null && focusSessionRepository.existsById(request.id())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        session.setId(request.id());
        session.setUserId(userId);
        session.setTaskId(request.taskId());
        session.setPlannedDurationSeconds(request.plannedDurationSeconds());
        session.setFocusedDurationSeconds(request.focusedDurationSeconds());
        session.setStartedAt(request.startedAt());
        session.setLastStartedAt(request.lastStartedAt());
        session.setEndedAt(request.endedAt());
        session.setStatus(request.status().trim());
        session.setCreatedAt(request.createdAt());
        session.setUpdatedAt(request.updatedAt());
        session.setDeletedAt(request.deletedAt());

        return focusSessionRepository.save(session);
    }
}
