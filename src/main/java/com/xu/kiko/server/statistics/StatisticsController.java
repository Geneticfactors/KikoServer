package com.xu.kiko.server.statistics;

import com.xu.kiko.server.auth.CurrentUser;
import com.xu.kiko.server.common.ApiResponse;
import com.xu.kiko.server.statistics.dto.StatisticsSummaryResponse;
import com.xu.kiko.server.user.CurrentUserPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 统计控制器
 * 提供当前用户专注和任务统计接口
 */
@RestController
public class StatisticsController {
    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    /**
     * 获取统计汇总
     *
     * @param currentUser 当前登录用户
     * @param period 统计周期，默认 week
     * @return 统计汇总
     */
    @GetMapping("/api/v1/statistics/summary")
    public ApiResponse<StatisticsSummaryResponse> summary(
            @CurrentUser CurrentUserPrincipal currentUser,
            @RequestParam(defaultValue = "week") String period
    ) {
        return ApiResponse.success(statisticsService.summary(currentUser.id(), period));
    }
}
