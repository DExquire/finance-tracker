-- Core schema for the finance tracker (PostgreSQL / Flyway-managed).

create table transactions (
    id          bigserial primary key,
    description varchar(160)   not null,
    amount      numeric(15, 2) not null,
    type        varchar(20)    not null,   -- TxType:   INCOME | EXPENSE
    category    varchar(20)    not null,   -- Category: SALARY | FOOD | TRANSPORT | HOUSING | ENTERTAINMENT | HEALTH | SHOPPING | UTILITIES | OTHER
    account     varchar(20)    not null,   -- Account:  CHECKING | SAVINGS | CARD | CASH
    tx_date     date           not null,
    note        varchar(500),
    version     bigint,
    created_at  timestamp,
    updated_at  timestamp
);

create index idx_transactions_date     on transactions (tx_date);
create index idx_transactions_type     on transactions (type);
create index idx_transactions_category on transactions (category);

-- Application accounts and their role (USER | ADMIN).
create table app_users (
    id       bigserial primary key,
    username varchar(60)  not null unique,
    password varchar(100) not null,
    role     varchar(20)  not null
);
