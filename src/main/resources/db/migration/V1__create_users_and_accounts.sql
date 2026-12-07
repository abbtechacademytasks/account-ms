create table users (
    id bigint generated always as identity (start with 6) primary key,
    first_name varchar(50) not null,
    last_name varchar(50) not null,
    email varchar(100) not null,
    password varchar(100) not null,
    role varchar(20) not null,
    created_at timestamp not null default current_timestamp,
    constraint users_email_key unique (email),
    constraint users_email_lowercase check (email = lower(email)),
    constraint users_role_check check (role in ('USER', 'ADMIN'))
);

create sequence account_number_sequence as bigint start with 9 maxvalue 9999999999999999;

create table accounts (
    id bigint generated always as identity (start with 9) primary key,
    account_number varchar(20) not null,
    currency varchar(3) not null,
    balance numeric(19, 2) not null default 0,
    status varchar(20) not null,
    user_id bigint not null references users (id),
    created_at timestamp not null default current_timestamp,
    constraint accounts_number_key unique (account_number),
    constraint accounts_number_format check (account_number ~ '^AZ[0-9]{16}$'),
    constraint accounts_currency_check check (currency in ('AZN', 'USD', 'EUR')),
    constraint accounts_status_check check (status in ('ACTIVE', 'BLOCKED', 'CLOSED')),
    constraint accounts_balance_check check (balance >= 0)
);

create index accounts_user_id_idx on accounts (user_id);
