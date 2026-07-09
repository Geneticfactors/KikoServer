package com.xu.kiko.server.user;

import com.xu.kiko.server.auth.CurrentUser;
import com.xu.kiko.server.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户控制器
 * 提供当前登录用户相关接口
 */
@RestController
public class UserController {
    // 用户业务服务
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 获取当前登录用户信息
     * @param currentUser 当前登录用户主体
     * @return 当前用户公开信息
     */
    @GetMapping("/api/v1/users/me")
    public ApiResponse<UserResponse> me(@CurrentUser CurrentUserPrincipal currentUser) {
        return ApiResponse.success(UserResponse.from(userService.getById(currentUser.id())));
    }
}
