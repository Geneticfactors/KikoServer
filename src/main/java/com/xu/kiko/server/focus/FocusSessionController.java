package com.xu.kiko.server.focus;

import com.xu.kiko.server.auth.CurrentUser;
import com.xu.kiko.server.common.ApiResponse;
import com.xu.kiko.server.focus.dto.FocusSessionBatchRequest;
import com.xu.kiko.server.focus.dto.FocusSessionResponse;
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
 * 专注记录同步控制器
 * 提供专注记录批量上传和增量拉取接口
 */
@RestController
public class FocusSessionController {
    // 专注记录同步业务服务
    private final FocusSessionService focusSessionService;

    public FocusSessionController(FocusSessionService focusSessionService) {
        this.focusSessionService = focusSessionService;
    }

    /**
     * 批量上传专注记录
     *
     * @param currentUser 当前登录用户
     * @param request 批量专注记录请求
     * @return 保存后的专注记录列表
     */
    @PostMapping("/api/v1/focus-sessions/batch")
    public ApiResponse<List<FocusSessionResponse>> saveBatch(
            @CurrentUser CurrentUserPrincipal currentUser,
            @Valid @RequestBody FocusSessionBatchRequest request
    ) {
        return ApiResponse.success(focusSessionService.saveBatch(currentUser.id(), request.focusSessions()));
    }

    /**
     * 拉取专注记录变更
     *
     * @param currentUser 当前登录用户
     * @param since 起始更新时间，为 null 时返回全部记录
     * @return 专注记录变更列表
     */
    @GetMapping("/api/v1/focus-sessions/changes")
    public ApiResponse<List<FocusSessionResponse>> changes(
            @CurrentUser CurrentUserPrincipal currentUser,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant since
    ) {
        return ApiResponse.success(focusSessionService.changes(currentUser.id(), since));
    }
}
