alter table users add column invite_code varchar(6);

update users
set invite_code = upper(substring(replace(cast(id as varchar), '-', ''), 1, 6))
where invite_code is null;

alter table users alter column invite_code set not null;
create unique index idx_users_invite_code on users(invite_code);

create table pair_invites (
    id uuid primary key,
    sender_id uuid not null references users(id),
    receiver_id uuid not null references users(id),
    status varchar(32) not null,
    created_at timestamptz not null,
    responded_at timestamptz,
    expires_at timestamptz not null,
    constraint chk_pair_invites_not_self check (sender_id <> receiver_id)
);

create index idx_pair_invites_sender_status on pair_invites(sender_id, status);
create index idx_pair_invites_receiver_status on pair_invites(receiver_id, status);
create index idx_pair_invites_between_status on pair_invites(sender_id, receiver_id, status);

create table pairs (
    id uuid primary key,
    user_a_id uuid not null references users(id),
    user_b_id uuid not null references users(id),
    status varchar(32) not null,
    created_at timestamptz not null,
    ended_at timestamptz,
    constraint chk_pairs_not_self check (user_a_id <> user_b_id)
);

create index idx_pairs_user_a_status on pairs(user_a_id, status);
create index idx_pairs_user_b_status on pairs(user_b_id, status);
create index idx_pairs_status_created_at on pairs(status, created_at);