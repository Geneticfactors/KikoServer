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
