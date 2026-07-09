package com.xu.kiko.server.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 密码服务
 * 负责密码加密和密码校验，隐藏具体加密算法细节
 */
@Service
public class PasswordService {
    // Spring Security 密码加密器
    private final PasswordEncoder passwordEncoder;

    public PasswordService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 加密明文密码
     *
     * @param rawPassword 明文密码
     * @return 密码哈希
     */
    public String hash(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * 校验明文密码是否匹配哈希
     *
     * @param rawPassword 明文密码
     * @param passwordHash 密码哈希
     * @return 是否匹配
     */
    public boolean matches(String rawPassword, String passwordHash) {
        return passwordEncoder.matches(rawPassword, passwordHash);
    }
}
