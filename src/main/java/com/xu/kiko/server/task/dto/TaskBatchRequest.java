package com.xu.kiko.server.task.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 任务批量上传请求 DTO
 */
public record TaskBatchRequest(
        @NotNull List<@Valid TaskRequest> tasks
) {
}
