create table loans (
    id bigserial primary key,
    book_id bigint not null references books (id),
    reader_name varchar(150) not null,
    reader_email varchar(255) not null,
    loan_date date not null,
    due_date date not null,
    return_date date,
    constraint chk_loans_due_date check (due_date >= loan_date),
    constraint chk_loans_return_date check (return_date is null or return_date >= loan_date)
);

create index idx_loans_book_id on loans (book_id);
