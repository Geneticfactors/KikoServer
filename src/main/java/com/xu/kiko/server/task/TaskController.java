package com.xu.kiko.server.task;

import com.xu.kiko.server.auth.CurrentUser;
import com.xu.kiko.server.common.ApiResponse;
import com.xu.kiko.server.task.dto.TaskBatchRequest;
import com.xu.kiko.server.task.dto.TaskResponse;
import com.xu.kiko.server.user.CurrentUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

/**
 * 任务同步控制器
 * 提供任务批量上传和增量拉取接口
 */
@RestController
public class TaskController {
    // 任务同步业务服务
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * 批量上传任务
     *
     * @param currentUser 当前登录用户
     * @param request 批量任务请求
     * @return 保存后的任务列表
     */
    @PostMapping("/api/v1/tasks/batch")
    public ApiResponse<List<TaskResponse>> saveBatch(
            @CurrentUser CurrentUserPrincipal currentUser,
            @Valid @RequestBody TaskBatchRequest request
    ) {
        return ApiResponse.success(taskService.saveBatch(currentUser.id(), request.tasks()));
    }

    /**
     * 拉取任务变更
     *
     * @param currentUser 当前登录用户
     * @param since 起始更新时间，为 null 时返回全部任务
     * @return 任务变更列表
     */
    @GetMapping("/api/v1/tasks/changes")
    public ApiResponse<List<TaskResponse>> changes(
            @CurrentUser CurrentUserPrincipal currentUser,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant since
    ) {
        return ApiResponse.success(taskService.changes(currentUser.id(), since));
    }
}
