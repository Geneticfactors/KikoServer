package com.xu.kiko.server.health;

import com.xu.kiko.server.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 健康检查控制器
 * 提供无需登录即可访问的服务存活检测接口
 */
@RestController
public class HealthController {

    /**
     * 查询服务健康状态
     *
     * @return status=ok 的统一响应
     */
    @GetMapping("/api/v1/health")
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.success(Map.of("status", "ok"));
    }
}
