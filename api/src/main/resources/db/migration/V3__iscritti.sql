-- Gli iscritti alla biblioteca, con il numero della tessera.
create table member (
    card_number   varchar(20)  primary key,
    first_name    varchar(100) not null,
    last_name     varchar(100) not null,
    email         varchar(200),
    registered_on date         not null
);
