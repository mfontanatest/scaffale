-- I libri del catalogo e le loro copie fisiche.
create table book (
    isbn           varchar(13)  primary key,
    title          varchar(200) not null,
    author         varchar(200) not null,
    published_year integer
);

-- Una copia ha il numero d'inventario del registro d'ingresso e la collocazione sullo scaffale.
create table book_copy (
    inventory_number varchar(20) primary key,
    isbn             varchar(13) not null references book (isbn),
    shelf            varchar(30) not null,
    status           varchar(20) not null
);
