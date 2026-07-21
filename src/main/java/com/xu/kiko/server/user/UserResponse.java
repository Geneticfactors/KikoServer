package com.xu.kiko.server.user;

import java.time.Instant;
import java.util.UUID;

/**
 * 用户公开信息响应 DTO
 *
 * @param id 用户 ID
 * @param nickname 用户昵称
 * @param email 用户邮箱
 * @param inviteCode 结对邀请码
 * @param createdAt 创建时间
 */
public record UserResponse(
        UUID id,
        String nickname,
        String email,
        String inviteCode,
        Instant createdAt
) {
    /**
     * 从用户实体创建响应 DTO
     *
     * @param user 用户实体
     * @return 用户公开信息
     */
    public static UserResponse from(UserEntity user) {
        return new UserResponse(user.getId(), user.getNickname(), user.getEmail(), user.getInviteCode(), user.getCreatedAt());
    }
}