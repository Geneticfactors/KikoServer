package com.xu.kiko.server.user;

import java.util.UUID;

/**
 * 当前登录用户主体
 * 保存从 JWT 中解析出的最小用户身份信息
 *
 * @param id 用户 ID
 * @param email 用户邮箱
 */
public record CurrentUserPrincipal(UUID id, String email) {
}
