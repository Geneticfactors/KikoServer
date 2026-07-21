package com.xu.kiko.server.task;

import com.xu.kiko.server.common.BusinessException;
import com.xu.kiko.server.common.ErrorCode;
import com.xu.kiko.server.level.LevelService;
import com.xu.kiko.server.task.dto.TaskRequest;
import com.xu.kiko.server.task.dto.TaskResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * 任务同步业务服务
 * 负责任务批量上传、幂等保存和增量拉取
 */
@Service
public class TaskService {
    // 任务仓库
    private final TaskRepository taskRepository;

    // 等级服务，用于任务同步成功后刷新 XP
    private final LevelService levelService;

    public TaskService(TaskRepository taskRepository, LevelService levelService) {
        this.taskRepository = taskRepository;
        this.levelService = levelService;
    }

    /**
     * 批量保存任务
     *
     * @param userId 当前用户 ID
     * @param requests 上传任务列表
     * @return 保存后的任务列表
     */
    @Transactional
    public List<TaskResponse> saveBatch(UUID userId, List<TaskRequest> requests) {
        List<TaskResponse> responses = requests.stream()
                .map(request -> saveOne(userId, request))
                .map(TaskResponse::from)
                .toList();
        taskRepository.flush();
        levelService.recalculate(userId);
        return responses;
    }

    /**
     * 拉取任务变更
     *
     * @param userId 当前用户 ID
     * @param since 起始更新时间，为 null 时返回全部任务
     * @return 任务变更列表
     */
    @Transactional(readOnly = true)
    public List<TaskResponse> changes(UUID userId, Instant since) {
        List<TaskEntity> tasks = since == null
                ? taskRepository.findByUserIdOrderByUpdatedAtAsc(userId)
                : taskRepository.findByUserIdAndUpdatedAtAfterOrderByUpdatedAtAsc(userId, since);

        return tasks.stream().map(TaskResponse::from).toList();
    }

    /**
     * 保存单个任务
     * 使用任务 ID 和用户 ID 实现用户隔离下的幂等 upsert
     */
    private TaskEntity saveOne(UUID userId, TaskRequest request) {
        TaskEntity task = taskRepository.findByIdAndUserId(request.id(), userId)
                .orElseGet(TaskEntity::new);

        if (task.getId() == null && taskRepository.existsById(request.id())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        task.setId(request.id());
        task.setUserId(userId);
        task.setTitle(request.title().trim());
        task.setNote(request.note());
        task.setCategory(request.category().trim());
        task.setEstimatedPomodoros(request.estimatedPomodoros());
        task.setCompletedPomodoros(request.completedPomodoros());
        task.setCompleted(request.completed());
        task.setCreatedAt(request.createdAt());
        task.setCompletedAt(request.completedAt());
        task.setUpdatedAt(request.updatedAt());
        task.setDeletedAt(request.deletedAt());

        return taskRepository.save(task);
    }
}
