package com.xu.kiko.server.level;

import com.xu.kiko.server.auth.CurrentUser;
import com.xu.kiko.server.common.ApiResponse;
import com.xu.kiko.server.level.dto.UserLevelResponse;
import com.xu.kiko.server.user.CurrentUserPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 等级控制器
 * 提供当前用户等级读取和重算接口
 */
@RestController
public class LevelController {
    private final LevelService levelService;

    public LevelController(LevelService levelService) {
        this.levelService = levelService;
    }

    @GetMapping("/api/v1/levels/me")
    public ApiResponse<UserLevelResponse> me(@CurrentUser CurrentUserPrincipal currentUser) {
        return ApiResponse.success(levelService.me(currentUser.id()));
    }

    @PostMapping("/api/v1/levels/me/recalculate")
    public ApiResponse<UserLevelResponse> recalculate(@CurrentUser CurrentUserPrincipal currentUser) {
        return ApiResponse.success(levelService.recalculate(currentUser.id()));
    }
}