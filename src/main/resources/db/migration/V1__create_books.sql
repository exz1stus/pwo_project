create table books (
    id bigserial primary key,
    title varchar(255) not null,
    author varchar(150) not null,
    isbn varchar(13) not null unique,
    publication_year int,
    total_copies int not null check (total_copies >= 0)
);
