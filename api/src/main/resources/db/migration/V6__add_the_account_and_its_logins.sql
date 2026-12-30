-- Lowtide has one owner. The id can only be true, so a second account can never exist,
-- even if two people sign up at the same moment.
create table account (
    id            boolean primary key default true check (id),
    email         text        not null,
    password_hash text        not null, -- made with Argon2id: the password itself is never saved
    created_at    timestamptz not null default now()
);

-- The tables of Spring Session, copied from its own schema-postgresql.sql.
create table spring_session (
    primary_id            char(36) not null primary key,
    session_id            char(36) not null,
    creation_time         bigint   not null,
    last_access_time      bigint   not null,
    max_inactive_interval int      not null,
    expiry_time           bigint   not null,
    principal_name        varchar(100)
);

create unique index spring_session_ix1 on spring_session (session_id);
create index spring_session_ix2 on spring_session (expiry_time);
create index spring_session_ix3 on spring_session (principal_name);

create table spring_session_attributes (
    session_primary_id char(36)     not null references spring_session (primary_id) on delete cascade,
    attribute_name     varchar(200) not null,
    attribute_bytes    bytea        not null,
    primary key (session_primary_id, attribute_name)
);
