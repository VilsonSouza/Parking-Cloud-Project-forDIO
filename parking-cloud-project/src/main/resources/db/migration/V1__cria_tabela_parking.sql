create table parking (
    id         varchar(255) not null primary key,
    license    varchar(255),
    state      varchar(255),
    model      varchar(255),
    color      varchar(255),
    entry_date timestamp,
    exit_date  timestamp,
    bill       double precision
);
