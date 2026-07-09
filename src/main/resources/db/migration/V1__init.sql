create table users (
                       id uuid primary key,
                       nickname varchar(64) not null,
                       email varchar(255) not null unique,
                       password_hash varchar(255) not null,
                       created_at timestamptz not null,
                       updated_at timestamptz not null,
                       last_login_at timestamptz
);