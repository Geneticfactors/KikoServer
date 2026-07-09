# Kiko 在线版 v1 实施计划（Android 与 KikoServer 分离项目版）

> 版本：v1.1  
> 更新时间：2026-07-09  
> Android 项目：`D:\IDE_Project\Android_Projects\Kiko`  
> 后端项目：`D:\IDE_Project\Backend_Projects\KikoServer`  
> 目标：让 Kiko 从纯本地 Android App 升级为具备账号登录、云端任务同步、云端专注记录同步、首次本地数据迁移、基础部署能力的在线应用。  
> 重要前提：Kiko 与 KikoServer 是两个独立项目。本文档必须能在关闭 Kiko、只打开 KikoServer 时，仍然帮助继续后端开发。

---

## 0. 当前状态快照

### 0.1 Kiko Android 当前状态

路径：

```text
D:\IDE_Project\Android_Projects\Kiko
```

当前技术：

- Android 原生 App。
- Kotlin + Jetpack Compose + Material3。
- MVVM + Clean Architecture。
- Room 本地数据库。
- DataStore Preferences。
- WorkManager。
- ForegroundService。
- 手动依赖装配：`AppDependencies`。
- 当前仍是本地优先 App。

当前账号状态：

- 账号已从手机号改为邮箱。
- 领域模型 `User` 使用 `email`。
- Room `users` 表使用 `email`。
- 本地注册/登录校验使用邮箱格式。
- Room 数据库已升到 version 4，并有 `phone -> email` 的迁移。

Kiko 当前核心数据：

- `users`
- `tasks`
- `focus_sessions`

Kiko 当前后续重点：

- Android 端暂时不要先大改 UI。
- 等 KikoServer 注册/登录 API 稳定后，再接 Retrofit。
- Android 端同步逻辑应继续保留 Room 作为本地缓存。

### 0.2 KikoServer 当前状态

路径：

```text
D:\IDE_Project\Backend_Projects\KikoServer
```

当前工程：

- 独立 Spring Boot 后端项目。
- Gradle Groovy。
- Java 17。
- package：`com.xu.kiko.server`
- group：`com.xu.kiko`
- 当前 Spring Boot：`4.1.0`
- 当前根项目名：`Kiko-server`

当前依赖：

- `spring-boot-starter-webmvc`
- `spring-boot-starter-security`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-flyway`
- `spring-boot-starter-validation`
- `spring-boot-starter-actuator`
- `flyway-database-postgresql`
- `postgresql`

当前已有文件：

```text
src/main/java/com/xu/kiko/server/KikoServerApplication.java
src/main/resources/application.yaml
src/main/resources/db/migration/V1__init.sql
src/test/java/com/xu/kiko/server/KikoServerApplicationTests.java
```

当前 `application.yaml` 已连接本机 PostgreSQL：

```yaml
spring:
  application:
    name: KikoServer

  datasource:
    url: jdbc:postgresql://localhost:5432/kiko
    username: postgres
    password: 本机PostgreSQL密码
    driver-class-name: org.postgresql.Driver

  jpa:
    hibernate:
      ddl-auto: validate
    open-in-view: false

  flyway:
    enabled: true
```

注意：

- 开发阶段可以先用 `postgres` 用户跑通。
- 上线前不要把数据库密码写死在 `application.yaml` 中，应改为环境变量。
- 后续建议新增 `application-local.yaml`，把本地密码从默认配置中挪走。

当前 `V1__init.sql` 已有最小 `users` 表：

```sql
create table users (
    id uuid primary key,
    nickname varchar(64) not null,
    email varchar(255) not null unique,
    password_hash varchar(255) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    last_login_at timestamptz
);
```

当前新增进展（2026-07-09）：

- S0-S4 已完成：健康检查、统一响应、全局异常、用户注册登录、JWT 鉴权、`/api/v1/users/me`。
- S5 已完成：任务表、任务实体/仓库/服务、批量上传、增量拉取、用户隔离保护。
- S6 已完成：专注记录表、实体/仓库/服务、批量上传、增量拉取、用户隔离保护。
- 额外完成 refresh token：`refresh_tokens` 表、`/api/v1/auth/refresh`、`/api/v1/auth/logout`、refresh token 轮换与撤销。
- 已新增 `docs/api-contract.md`，作为 Android 接入前的后端主契约。
- 默认配置已改为环境变量占位；本机密码请放在不提交的 `application-local.yaml` 中，可参考 `src/main/resources/application-local.example.yaml`。

### 0.3 当前开发结论

现在第一优先级不是继续改 Android，而是先让 KikoServer 完成后端基础闭环：

```text
KikoServer 启动成功
PostgreSQL 连接成功
Flyway 建表成功
健康检查接口可访问
注册接口可用
登录接口可用
JWT 鉴权可用
```

完成后再回到 Kiko Android 接入网络层。

---

## 1. 两项目协作原则

### 1.1 项目边界

Android 项目只负责：

- UI。
- 本地 Room 缓存。
- 本地专注计时可靠性。
- 调用 KikoServer API。
- 离线操作与后台同步。

KikoServer 项目只负责：

- 用户账号。
- 密码安全。
- JWT 鉴权。
- 任务云端存储。
- 专注记录云端存储。
- 用户数据隔离。
- 后续排行榜、等级、好友关系等在线能力。

### 1.2 开发切换规则

当打开 KikoServer 项目时，优先做：

1. 数据库迁移。
2. Entity / Repository。
3. Service。
4. Controller。
5. 安全配置。
6. API 测试。

当打开 Kiko Android 项目时，优先做：

1. API 契约对齐。
2. Retrofit DTO。
3. Repository 接入。
4. Room 缓存与同步状态。
5. UI 状态提示。

不要在两个项目同时做大范围重构。每次只完成一个后端接口闭环，再回 Android 接。

### 1.3 API 契约同步方式

因为 Kiko 和 KikoServer 分开管理，必须有一个稳定的接口契约位置。

推荐在两个项目中都保留一份接口文档：

```text
Kiko/docs/api-contract.md
KikoServer/docs/api-contract.md
```

第一版可以先只在 KikoServer 维护主文档，Android 侧按需复制更新。

接口变更流程：

1. 先改 KikoServer 的 API 契约。
2. 实现后端接口。
3. 用 HTTP Client / Postman / IntelliJ HTTP 文件验证。
4. 再改 Kiko Android 的 DTO 和 Repository。
5. 最后跑 Android 测试。

---

## 2. v1 目标边界

### 2.1 v1 必须实现

- 用户可以用邮箱注册账号。
- 用户可以用邮箱和密码登录。
- Android 端保存登录态。
- 用户任务可以同步到服务端。
- 用户专注记录可以同步到服务端。
- Room 继续作为本地缓存，支持弱网或无网时使用。
- 老用户可以把已有本地任务和专注记录迁移到云端。
- 服务端能够按用户隔离数据。
- 后端可以部署到一台云服务器，并通过 HTTPS 提供 API。

### 2.2 v1 暂不实现

- 好友系统。
- 结对专注。
- 实时 WebSocket。
- 排行榜。
- 等级系统。
- 多设备复杂冲突合并。
- 管理后台。
- 支付、会员、订阅。
- 服务端推送。

### 2.3 v1 产品定义

v1 不追求完整社交在线应用，而是让 Kiko 先具备：

```text
可登录
可云备份
可跨设备恢复基础数据
可离线继续使用
```

这一步完成后，再做排行榜、等级、好友、结对等功能。

---

## 3. KikoServer 单独打开后的开发导航

这一节是为了在关闭 Kiko、只打开 KikoServer 时使用。

### 3.1 打开 KikoServer 后先检查

在 KikoServer 根目录：

```powershell
cd D:\IDE_Project\Backend_Projects\KikoServer
```

检查 Java / Gradle：

```powershell
.\gradlew --version
```

检查 PostgreSQL：

```sql
SELECT current_database();
```

必须返回：

```text
kiko
```

### 3.2 第一次启动目标

第一阶段只追求启动成功：

```text
Spring Boot 启动成功
Tomcat 监听 8080
Flyway 成功执行 V1__init.sql
DataGrip 中能看到 users 和 flyway_schema_history
```

启动命令：

```powershell
.\gradlew bootRun
```

成功日志应包含：

```text
Tomcat started on port 8080
Started KikoServerApplication
```

### 3.3 如果启动失败

如果报 DataSource 错误：

- 检查 `application.yaml` 中 `url` 是否是 `jdbc:postgresql://localhost:5432/kiko`。
- 检查 `username` 是否能连接数据库。
- 检查 `password` 是否正确。
- 检查 PostgreSQL 服务是否启动。

如果报 Flyway 错误：

- 检查 `V1__init.sql` 是否在 `src/main/resources/db/migration/`。
- 检查文件名必须是 `V1__init.sql`，两个下划线。
- 如果数据库已有失败记录，可在开发库中清理后重跑。清理前确认没有重要数据。

如果报 Security 默认登录页：

- 这是正常的，因为 Spring Security 默认保护接口。
- 后续会写 `SecurityConfig` 放行健康检查和认证接口。

### 3.4 KikoServer 当前最小下一步

按这个顺序做：

1. 后端主体 S0-S6 已完成并通过 `.\gradlew.bat test`。
2. 下一步建议切换到 Android 项目，按 A0-A2 接入账号网络层。
3. Android 账号接入完成后，再做 A3/A4 同步和首次本地数据迁移。

---

## 4. KikoServer 推荐包结构

当前根包：

```text
com.xu.kiko.server
```

推荐结构：

```text
src/main/java/com/xu/kiko/server
  KikoServerApplication.java

  common
    ApiResponse.java
    ApiError.java
    ErrorCode.java
    GlobalExceptionHandler.java

  config
    SecurityConfig.java
    WebConfig.java

  health
    HealthController.java

  auth
    AuthController.java
    AuthService.java
    PasswordService.java
    JwtTokenProvider.java
    dto
      RegisterRequest.java
      LoginRequest.java
      AuthResponse.java

  user
    UserEntity.java
    UserRepository.java
    UserService.java

  task
    TaskController.java
    TaskService.java
    TaskEntity.java
    TaskRepository.java
    dto

  focus
    FocusSessionController.java
    FocusSessionService.java
    FocusSessionEntity.java
    FocusSessionRepository.java
    dto

  sync
    SyncController.java
    SyncService.java
    dto
```

---

## 5. 数据库设计

### 5.1 users 表

当前已创建最小版本：

```sql
create table users (
    id uuid primary key,
    nickname varchar(64) not null,
    email varchar(255) not null unique,
    password_hash varchar(255) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    last_login_at timestamptz
);
```

后续可以增加：

```sql
create index idx_users_email on users(email);
```

说明：

- 邮箱是 Kiko 在线版账号标识。
- 服务端只保存 `password_hash`。
- 密码必须用 bcrypt，不沿用 Android 本地 SHA-256。

### 5.2 refresh_tokens 表

建议 V2 迁移新增：

```sql
create table refresh_tokens (
    id uuid primary key,
    user_id uuid not null references users(id),
    token_hash varchar(255) not null,
    expires_at timestamptz not null,
    revoked_at timestamptz,
    created_at timestamptz not null
);

create index idx_refresh_tokens_user_id on refresh_tokens(user_id);
```

### 5.3 tasks 表

建议后续迁移新增：

```sql
create table tasks (
    id uuid primary key,
    user_id uuid not null references users(id),
    title varchar(120) not null,
    note text,
    category varchar(32) not null,
    estimated_pomodoros int not null,
    completed_pomodoros int not null,
    is_completed boolean not null,
    created_at timestamptz not null,
    completed_at timestamptz,
    updated_at timestamptz not null,
    deleted_at timestamptz
);

create index idx_tasks_user_id on tasks(user_id);
create index idx_tasks_user_updated_at on tasks(user_id, updated_at);
create index idx_tasks_user_deleted_at on tasks(user_id, deleted_at);
```

### 5.4 focus_sessions 表

建议后续迁移新增：

```sql
create table focus_sessions (
    id uuid primary key,
    user_id uuid not null references users(id),
    task_id uuid,
    planned_duration_seconds bigint not null,
    focused_duration_seconds bigint not null,
    started_at timestamptz not null,
    last_started_at timestamptz,
    ended_at timestamptz,
    status varchar(32) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null,
    deleted_at timestamptz
);

create index idx_focus_sessions_user_id on focus_sessions(user_id);
create index idx_focus_sessions_user_started_at on focus_sessions(user_id, started_at);
create index idx_focus_sessions_user_task_id on focus_sessions(user_id, task_id);
create index idx_focus_sessions_user_updated_at on focus_sessions(user_id, updated_at);
```

说明：

- `task_id` 可以不强制外键，避免任务删除后专注历史无法保留。
- v1 专注记录以完成后上传为主，不做实时同步。

---

## 6. API 契约

### 6.1 统一返回结构

成功：

```json
{
  "data": {},
  "error": null
}
```

失败：

```json
{
  "data": null,
  "error": {
    "code": "INVALID_CREDENTIALS",
    "message": "Invalid email or password"
  }
}
```

### 6.2 健康检查

```http
GET /api/v1/health
```

响应：

```json
{
  "data": {
    "status": "ok"
  },
  "error": null
}
```

### 6.3 注册

```http
POST /api/v1/auth/register
```

请求：

```json
{
  "nickname": "Kiko",
  "email": "kiko@example.com",
  "password": "password123"
}
```

响应：

```json
{
  "data": {
    "user": {
      "id": "uuid",
      "nickname": "Kiko",
      "email": "kiko@example.com",
      "createdAt": "2026-07-05T10:00:00Z"
    },
    "accessToken": "xxx",
    "refreshToken": "yyy"
  },
  "error": null
}
```

### 6.4 登录

```http
POST /api/v1/auth/login
```

请求：

```json
{
  "email": "kiko@example.com",
  "password": "password123"
}
```

### 6.5 刷新 Token

```http
POST /api/v1/auth/refresh
```

请求：

```json
{
  "refreshToken": "yyy"
}
```

### 6.6 退出登录

```http
POST /api/v1/auth/logout
Authorization: Bearer access_token
```

### 6.7 当前用户

```http
GET /api/v1/users/me
Authorization: Bearer access_token
```

### 6.8 任务同步接口

增量拉取：

```http
GET /api/v1/tasks/changes?since=2026-07-05T10:00:00Z
Authorization: Bearer access_token
```

批量上传：

```http
POST /api/v1/tasks/batch
Authorization: Bearer access_token
```

### 6.9 专注记录同步接口

增量拉取：

```http
GET /api/v1/focus-sessions/changes?since=2026-07-05T10:00:00Z
Authorization: Bearer access_token
```

批量上传：

```http
POST /api/v1/focus-sessions/batch
Authorization: Bearer access_token
```

---

## 7. KikoServer 阶段计划

### 阶段 S0：启动闭环

目标：

```text
后端能连接 PostgreSQL 并启动
Flyway 能建表
健康检查接口可访问
```

任务：

- [ ] 确认 DataGrip 中 `SELECT current_database();` 返回 `kiko`。
- [x] 确认 `application.yaml` 连接 `jdbc:postgresql://localhost:5432/kiko`。
- [x] 确认 `V1__init.sql` 可被 Flyway 执行。
- [x] 运行 `.\gradlew bootRun`。
- [ ] DataGrip 中确认出现 `users` 和 `flyway_schema_history`。
- [x] 新增 `HealthController`。
- [x] 放行 `/api/v1/health`。
- [x] 浏览器访问 `http://localhost:8080/api/v1/health`。

验收：

```text
GET /api/v1/health 返回 status=ok
```

### 阶段 S1：基础工程结构

目标：

```text
后端有清晰的 common/config/auth/user 包结构
```

任务：

- [x] 新增 `common.ApiResponse`。
- [x] 新增 `common.ApiError`。
- [x] 新增 `common.ErrorCode`。
- [x] 新增 `common.GlobalExceptionHandler`。
- [x] 新增 `config.SecurityConfig`。
- [x] 建立 `auth`、`user` 包。

验收：

```text
所有接口都返回统一结构
异常不会直接暴露 Spring 默认错误页
```

### 阶段 S2：用户实体与仓库

目标：

```text
服务端能读写 users 表
```

任务：

- [x] 新增 `user.UserEntity`。
- [x] 新增 `user.UserRepository`。
- [x] 新增 `user.UserService`。
- [x] 增加按邮箱查询方法：`findByEmail`。
- [x] 增加邮箱唯一性判断。

验收：

```text
Repository 测试能插入和查询用户
```

### 阶段 S3：注册接口

目标：

```text
用户可以通过邮箱注册
```

任务：

- [x] 新增 `auth.dto.RegisterRequest`。
- [x] 新增请求校验：昵称、邮箱、密码。
- [x] 新增 `PasswordService`，使用 bcrypt。
- [x] 新增 `AuthService.register`。
- [x] 新增 `AuthController.register`。
- [x] 重复邮箱返回 `EMAIL_ALREADY_REGISTERED`。

验收：

```text
POST /api/v1/auth/register 可以创建用户
重复邮箱不能注册
数据库 password_hash 不是明文密码
```

### 阶段 S4：登录与 JWT

目标：

```text
用户可以登录并拿到 Token
```

任务：

- [x] 新增 `LoginRequest`。
- [x] 新增 `AuthResponse`。
- [x] 新增 JWT 配置。
- [x] 新增 `JwtTokenProvider`。
- [x] 登录成功返回 accessToken。
- [x] 错误邮箱或密码返回 `INVALID_CREDENTIALS`。
- [x] 配置 Security Filter。
- [x] 保护 `/api/v1/users/me`。

验收：

```text
POST /api/v1/auth/login 返回 accessToken
GET /api/v1/users/me 不带 token 返回 401
GET /api/v1/users/me 带 token 返回当前用户
```

### 阶段 S5：任务云端模型

目标：

```text
服务端能保存和同步任务
```

任务：

- [x] 新增 tasks 表迁移。
- [x] 新增 `TaskEntity`。
- [x] 新增 `TaskRepository`。
- [x] 新增 `TaskService`。
- [x] 新增批量上传接口。
- [x] 新增增量拉取接口。
- [x] 所有查询必须按当前用户过滤。

验收：

```text
用户 A 不能读取或覆盖用户 B 的任务
批量上传任务后能增量拉取
```

### 阶段 S6：专注记录云端模型

目标：

```text
服务端能保存和同步专注记录
```

任务：

- [x] 新增 focus_sessions 表迁移。
- [x] 新增 `FocusSessionEntity`。
- [x] 新增 `FocusSessionRepository`。
- [x] 新增 `FocusSessionService`。
- [x] 新增批量上传接口。
- [x] 新增增量拉取接口。

验收：

```text
完成的专注记录能上传
换设备登录后能拉回专注历史
```

---

## 8. Android 阶段计划

Android 侧等 KikoServer S3/S4 完成后再开始接入。

### 阶段 A0：网络基础

- [ ] 添加 Retrofit / OkHttp / JSON converter。
- [ ] 新增 `data/remote` 包。
- [ ] 新增 `ApiClient`。
- [ ] 新增 `AuthApi`。
- [ ] 新增 DTO。

### 阶段 A1：Token 保存

- [ ] 新增 `TokenStore`。
- [ ] 用 DataStore 保存 access token / refresh token / current user。
- [ ] 新增 OkHttp Interceptor。

### 阶段 A2：AuthRepository 接入

- [ ] 新增 `OnlineAuthRepository`。
- [ ] 替换 `AppDependencies.authRepository()`。
- [ ] 登录注册调用 KikoServer。
- [ ] 失败码映射到现有 UI。

### 阶段 A3：任务同步

- [ ] Room `TaskEntity` 新增 `syncStatus`、`lastSyncedAtEpochMillis`、`deletedAtEpochMillis`。
- [ ] 新增 `TaskApi`。
- [ ] 新增 `SyncingTaskRepository`。
- [ ] 新增 `SyncWorker`。

### 阶段 A4：专注记录同步

- [ ] Room `FocusSessionEntity` 新增同步字段。
- [ ] 新增 `FocusSessionApi`。
- [ ] 新增 `SyncingFocusSessionRepository`。
- [ ] 完成专注后后台上传。

---

## 9. 同步策略

v1 同步原则：

```text
本地优先展示
有网时后台同步
冲突时 updatedAt 较新的版本胜出
删除使用软删除
专注完成记录尽量只追加
```

本地新增任务：

1. 写 Room。
2. 标记 `PENDING_CREATE`。
3. UI 立即显示。
4. WorkManager 后台上传。
5. 成功后标记 `SYNCED`。

本地编辑任务：

1. 更新 Room。
2. 更新 `updatedAtEpochMillis`。
3. 标记 `PENDING_UPDATE`。
4. 后台上传。

本地删除任务：

1. 设置 `deletedAtEpochMillis`。
2. 标记 `PENDING_DELETE`。
3. UI 默认过滤 deleted。
4. 后台上传软删除。

冲突处理：

```text
如果本地 updatedAt > 服务端 updatedAt：上传本地版本
如果服务端 updatedAt > 本地 updatedAt：覆盖本地版本
如果相等：不处理
```

---

## 10. 首次本地数据迁移

登录成功后，Android 检测是否存在本地旧数据。

如果存在，显示迁移确认：

```text
检测到本机已有任务和专注记录，是否上传到当前账号？
```

用户确认后：

1. 找出本地任务。
2. 找出本地专注记录。
3. 上传时统一归属当前服务端用户。
4. 服务端批量接口按 ID 幂等合并。
5. 上传成功后标记迁移完成。

DataStore 建议保存：

```text
cloudMigrationCompletedUserId
cloudMigrationCompletedAt
```

---

## 11. 安全与配置

### 11.1 本地开发配置

开发期可以先使用：

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/kiko
    username: postgres
    password: 本机PostgreSQL密码
```

### 11.2 后续必须改为环境变量

上线前改成：

```yaml
spring:
  datasource:
    url: ${DATABASE_URL}
    username: ${DATABASE_USERNAME}
    password: ${DATABASE_PASSWORD}

kiko:
  jwt:
    access-token-secret: ${JWT_ACCESS_SECRET}
    refresh-token-secret: ${JWT_REFRESH_SECRET}
```

### 11.3 不要提交的内容

KikoServer 不要提交：

```text
.env
application-local.yaml
真实数据库密码
真实 JWT secret
```

---

## 12. 测试清单

### 12.1 KikoServer 测试

- [ ] `.\gradlew test`
- [ ] 注册成功。
- [ ] 重复邮箱注册失败。
- [ ] 登录成功。
- [ ] 错误密码登录失败。
- [ ] 未带 token 访问受保护接口失败。
- [ ] 带 token 访问 `/api/v1/users/me` 成功。
- [ ] 用户只能访问自己的任务。
- [ ] 用户只能访问自己的专注记录。

### 12.2 Kiko Android 测试

- [ ] `.\gradlew testDebugUnitTest`
- [ ] 邮箱注册 UI 校验。
- [ ] 邮箱登录 UI 校验。
- [ ] Token 保存。
- [ ] 无网创建任务。
- [ ] 恢复网络后同步。
- [ ] 首次迁移不重复上传。

---

## 13. 推荐开发顺序

严格按这个顺序：

1. KikoServer S0：启动闭环。
2. KikoServer S1：基础结构。
3. KikoServer S2：用户实体。
4. KikoServer S3：注册接口。
5. KikoServer S4：登录与 JWT。
6. Kiko Android A0-A2：接入账号。
7. KikoServer S5：任务同步。
8. Kiko Android A3：任务同步。
9. KikoServer S6：专注记录同步。
10. Kiko Android A4：专注记录同步。
11. 首次迁移。
12. 部署。

不要先做排行榜。

不要先做好友。

不要先做 WebSocket。

不要先大改 Android UI。

---

## 14. 最小可发布版本定义

当以下能力全部完成，就可以认为 Kiko 在线版 v1 达标：

```text
邮箱注册登录可用
JWT 鉴权可用
任务云同步可用
专注记录云同步可用
Room 本地缓存可用
无网使用可用
恢复网络后自动同步可用
首次本地数据迁移可用
后端 HTTPS 部署可用
数据库备份可用
```

这个版本不花哨，但它是后续所有在线能力的地基。
