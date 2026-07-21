package com.xu.kiko.server.user;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * 用户数据库实体
 * 映射 users 表，保存账号基础信息和密码哈希
 */
@Entity
@Table(name = "users")
public class UserEntity {
    // 用户唯一标识
    @Id
    private UUID id;

    // 用户昵称
    @Column(nullable = false, length = 64)
    private String nickname;

    // 邮箱账号，唯一
    @Column(nullable = false, unique = true)
    private String email;

    // 密码哈希，不保存明文密码
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // 结对邀请码
    @Column(name = "invite_code", nullable = false, unique = true, length = 6)
    private String inviteCode;

    // 创建时间
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    // 更新时间
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // 最后登录时间
    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getLastLoginAt() {
        return lastLoginAt;
    }

    public void setLastLoginAt(Instant lastLoginAt) {
        this.lastLoginAt = lastLoginAt;
    }
}
