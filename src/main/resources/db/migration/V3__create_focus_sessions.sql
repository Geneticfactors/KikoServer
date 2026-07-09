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
