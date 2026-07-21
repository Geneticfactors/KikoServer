create table user_levels (
    user_id uuid primary key references users(id),
    total_xp bigint not null,
    level int not null,
    updated_at timestamptz not null
);

create index idx_user_levels_level_xp on user_levels(level desc, total_xp desc);