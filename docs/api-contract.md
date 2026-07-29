# KikoServer API 契约

基础路径：`/api/v1`

所有接口均返回：

```json
{
  "data": {},
  "error": null
}
```

或：

```json
{
  "data": null,
  "error": {
    "code": "INVALID_REQUEST",
    "message": "Invalid request"
  }
}
```

## 公开接口

### 健康检查

`GET /health`

响应：

```json
{
  "data": {
    "status": "ok"
  },
  "error": null
}
```

### 注册

`POST /auth/register`

请求：

```json
{
  "nickname": "Kiko",
  "email": "kiko@example.com",
  "password": "password123"
}
```

响应数据：

```json
{
  "user": {
    "id": "uuid",
    "nickname": "Kiko",
    "email": "kiko@example.com",
    "createdAt": "2026-07-09T10:00:00Z"
  },
  "accessToken": "jwt",
  "refreshToken": "opaque-refresh-token"
}
```

### 登录

`POST /auth/login`

请求：

```json
{
  "email": "kiko@example.com",
  "password": "password123"
}
```

响应数据：同注册接口。

### 刷新令牌

`POST /auth/refresh`

请求：

```json
{
  "refreshToken": "opaque-refresh-token"
}
```

响应数据：同注册接口。刷新时会轮换令牌：旧的刷新令牌会被撤销，并返回新的刷新令牌。

## 需认证接口

请求时发送 `Authorization: Bearer <accessToken>`。

### 退出登录

`POST /auth/logout`

请求：

```json
{
  "refreshToken": "opaque-refresh-token"
}
```

响应：

```json
{
  "data": null,
  "error": null
}
```

### 当前用户

`GET /users/me`

响应数据：

```json
{
  "id": "uuid",
  "nickname": "Kiko",
  "email": "kiko@example.com",
  "createdAt": "2026-07-09T10:00:00Z"
}
```

### 上传任务

`POST /tasks/batch`

请求：

```json
{
  "tasks": [
    {
      "id": "uuid",
      "title": "Read",
      "note": null,
      "category": "study",
      "estimatedPomodoros": 2,
      "completedPomodoros": 0,
      "completed": false,
      "createdAt": "2026-07-09T10:00:00Z",
      "completedAt": null,
      "updatedAt": "2026-07-09T10:00:00Z",
      "deletedAt": null
    }
  ]
}
```

响应数据：已保存的任务数组。

### 拉取任务变更

`GET /tasks/changes?since=2026-07-09T10:00:00Z`

`since` 为可选参数。响应数据为数组，按 `updatedAt` 升序排列。

### 上传专注会话

`POST /focus-sessions/batch`

请求：

```json
{
  "focusSessions": [
    {
      "id": "uuid",
      "taskId": "uuid",
      "plannedDurationSeconds": 1500,
      "focusedDurationSeconds": 1500,
      "startedAt": "2026-07-09T10:00:00Z",
      "lastStartedAt": "2026-07-09T10:00:00Z",
      "endedAt": "2026-07-09T10:25:00Z",
      "status": "COMPLETED",
      "createdAt": "2026-07-09T10:00:00Z",
      "updatedAt": "2026-07-09T10:25:00Z",
      "deletedAt": null
    }
  ]
}
```

响应数据：已保存的专注会话数组。

### 拉取专注会话变更

`GET /focus-sessions/changes?since=2026-07-09T10:00:00Z`

`since` 为可选参数。响应数据为数组，按 `updatedAt` 升序排列。


### 统计汇总

`GET /statistics/summary?period=week`

`period` 为可选参数，支持 `today`、`week`、`month` 和 `year`。默认值为 `week`。

响应数据：

```json
{
  "period": "week",
  "totalFocusMinutes": 320,
  "completedFocusSessions": 12,
  "completedTasks": 8,
  "createdTasks": 14,
  "taskCompletionRate": 57,
  "streakDays": 5,
  "dailyFocusMinutes": [
    { "date": "2026-07-13", "minutes": 45 },
    { "date": "2026-07-14", "minutes": 80 }
  ]
}
```


### 当前用户等级

`GET /levels/me`

如果当前用户尚未持久化等级记录，服务端会先重新计算并保存，再返回结果。

响应数据：

```json
{
  "totalXp": 860,
  "level": 5,
  "currentLevelBaseXp": 700,
  "nextLevelXp": 1000,
  "progressPercent": 53
}
```

### 重新计算当前用户等级

`POST /levels/me/recalculate`

强制根据专注会话和任务重新计算经验值与等级，然后返回已保存的等级汇总。

响应数据：同当前用户等级接口。


### 专注排行

`GET /rankings/focus?period=week&limit=50`

`period` 为可选参数，支持 `week` 和 `month`。默认值为 `week`。`limit` 为可选参数，默认值为 `50`，最大值为 `100`。

响应数据：

```json
{
  "period": "week",
  "myRank": 12,
  "items": [
    {
      "rank": 1,
      "userId": "uuid",
      "nickname": "Kiko",
      "level": 5,
      "value": 620
    }
  ]
}
```

### 经验值排行

`GET /rankings/xp?limit=50`

`limit` 为可选参数，默认值为 `50`，最大值为 `100`。响应中的 `period` 固定为 `all`。

响应数据：同专注排行接口。`value` 为总经验值。

### 结对

`GET /pairs/me`

返回当前用户的邀请码、当前有效结对（如存在）以及待处理邀请数量。

响应数据：

```json
{
  "inviteCode": "ABC123",
  "pair": {
    "id": "uuid",
    "status": "ACTIVE",
    "partner": {
      "userId": "uuid",
      "nickname": "Kiko",
      "inviteCode": "ZX9P2Q",
      "level": 5
    },
    "createdAt": "2026-07-21T08:00:00Z",
    "endedAt": null
  },
  "pendingReceivedInvites": 1,
  "pendingSentInvites": 0
}
```

`POST /pair-invites`

请求：

```json
{
  "receiverInviteCode": "ABC123"
}
```

创建一个待处理的一对一结对邀请。邀请码由 6 个字符组成，可使用 `A-Z` 和 `0-9`。用户不能邀请自己；已有有效结对的用户不能创建或接受其他结对。

`GET /pair-invites/me`

返回待处理的收到邀请和发出邀请。

`POST /pair-invites/{inviteId}/accept`

作为接收方接受待处理邀请，并创建有效结对。同两个用户之间的其他待处理邀请会被取消。

`POST /pair-invites/{inviteId}/reject`

作为接收方拒绝待处理邀请。

`POST /pair-invites/{inviteId}/cancel`

作为发送方取消待处理邀请。

`DELETE /pairs/me`

结束当前有效结对。

`GET /pairs/me/summary`

返回当前有效结对的统计信息。

响应数据：

```json
{
  "partner": {
    "userId": "uuid",
    "nickname": "Kiko",
    "inviteCode": "ZX9P2Q",
    "level": 5
  },
  "myTodayFocusMinutes": 45,
  "partnerTodayFocusMinutes": 30,
  "bothCompletedToday": true,
  "weekPairFocusMinutes": 260,
  "pairStreakDays": 3
}
```

结对专注经验值加成会根据专注明细重新计算：当有效结对中的两个用户在同一个服务端本地自然日内，都至少完成一个未删除的 `COMPLETED` 专注会话时，双方当天的专注经验值都会额外计入一次。

## 错误码

- `INVALID_REQUEST`
- `UNAUTHORIZED`
- `FORBIDDEN`
- `NOT_FOUND`
- `EMAIL_ALREADY_REGISTERED`
- `INVALID_CREDENTIALS`
- `INVALID_REFRESH_TOKEN`
- `INTERNAL_ERROR`
