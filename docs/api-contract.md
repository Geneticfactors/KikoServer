# KikoServer API Contract

Base path: `/api/v1`

All endpoints return:

```json
{
  "data": {},
  "error": null
}
```

or:

```json
{
  "data": null,
  "error": {
    "code": "INVALID_REQUEST",
    "message": "Invalid request"
  }
}
```

## Public Endpoints

### Health

`GET /health`

Response:

```json
{
  "data": {
    "status": "ok"
  },
  "error": null
}
```

### Register

`POST /auth/register`

Request:

```json
{
  "nickname": "Kiko",
  "email": "kiko@example.com",
  "password": "password123"
}
```

Response data:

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

### Login

`POST /auth/login`

Request:

```json
{
  "email": "kiko@example.com",
  "password": "password123"
}
```

Response data: same as register.

### Refresh Token

`POST /auth/refresh`

Request:

```json
{
  "refreshToken": "opaque-refresh-token"
}
```

Response data: same as register. Refresh rotates the token: the old refresh token is revoked and a new one is returned.

## Authenticated Endpoints

Send `Authorization: Bearer <accessToken>`.

### Logout

`POST /auth/logout`

Request:

```json
{
  "refreshToken": "opaque-refresh-token"
}
```

Response:

```json
{
  "data": null,
  "error": null
}
```

### Current User

`GET /users/me`

Response data:

```json
{
  "id": "uuid",
  "nickname": "Kiko",
  "email": "kiko@example.com",
  "createdAt": "2026-07-09T10:00:00Z"
}
```

### Upload Tasks

`POST /tasks/batch`

Request:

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

Response data: saved task array.

### Pull Task Changes

`GET /tasks/changes?since=2026-07-09T10:00:00Z`

`since` is optional. Response data is an array ordered by `updatedAt` ascending.

### Upload Focus Sessions

`POST /focus-sessions/batch`

Request:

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

Response data: saved focus session array.

### Pull Focus Session Changes

`GET /focus-sessions/changes?since=2026-07-09T10:00:00Z`

`since` is optional. Response data is an array ordered by `updatedAt` ascending.


### Statistics Summary

`GET /statistics/summary?period=week`

`period` is optional and supports `today`, `week`, `month`, and `year`. The default is `week`.

Response data:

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


### Current User Level

`GET /levels/me`

If the current user has no persisted level record yet, the server recalculates and saves one before returning.

Response data:

```json
{
  "totalXp": 860,
  "level": 5,
  "currentLevelBaseXp": 700,
  "nextLevelXp": 1000,
  "progressPercent": 53
}
```

### Recalculate Current User Level

`POST /levels/me/recalculate`

Forces XP and level recalculation from focus sessions and tasks, then returns the saved level summary.

Response data: same as current user level.


### Focus Ranking

`GET /rankings/focus?period=week&limit=50`

`period` is optional and supports `week` and `month`. The default is `week`. `limit` is optional, defaults to `50`, and is capped at `100`.

Response data:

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

### XP Ranking

`GET /rankings/xp?limit=50`

`limit` is optional, defaults to `50`, and is capped at `100`. The response `period` is always `all`.

Response data: same as focus ranking. `value` is total XP.

### Pairing

`GET /pairs/me`

Returns the current user's invite code, active pair if present, and pending invite counts.

Response data:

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

Request:

```json
{
  "receiverInviteCode": "ABC123"
}
```

Creates a pending one-to-one pair invite. Invite codes are 6 characters using `A-Z` and `0-9`. Users cannot invite themselves, and users with an active pair cannot create or accept another pair.

`GET /pair-invites/me`

Returns pending received and sent invites.

`POST /pair-invites/{inviteId}/accept`

Accepts a pending invite as the receiver and creates an active pair. Other pending invites between the same two users are cancelled.

`POST /pair-invites/{inviteId}/reject`

Rejects a pending invite as the receiver.

`POST /pair-invites/{inviteId}/cancel`

Cancels a pending invite as the sender.

`DELETE /pairs/me`

Ends the current active pair.

`GET /pairs/me/summary`

Returns pair statistics for the current active pair.

Response data:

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

Pair focus XP bonus is recalculated from focus details: when both active pair users complete at least one non-deleted `COMPLETED` focus session on the same server-local natural day, each user's focus XP for that day is counted once more.
## Error Codes

- `INVALID_REQUEST`
- `UNAUTHORIZED`
- `FORBIDDEN`
- `NOT_FOUND`
- `EMAIL_ALREADY_REGISTERED`
- `INVALID_CREDENTIALS`
- `INVALID_REFRESH_TOKEN`
- `INTERNAL_ERROR`

