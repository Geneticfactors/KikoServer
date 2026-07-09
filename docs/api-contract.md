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

## Error Codes

- `INVALID_REQUEST`
- `UNAUTHORIZED`
- `FORBIDDEN`
- `NOT_FOUND`
- `EMAIL_ALREADY_REGISTERED`
- `INVALID_CREDENTIALS`
- `INVALID_REFRESH_TOKEN`
- `INTERNAL_ERROR`
