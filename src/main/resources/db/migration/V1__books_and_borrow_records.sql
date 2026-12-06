CREATE TABLE books (
    id         UUID PRIMARY KEY,
    title      VARCHAR(255) NOT NULL,
    author     VARCHAR(255) NOT NULL,
    available  BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE borrow_records (
    id           UUID PRIMARY KEY,
    book_id      UUID NOT NULL REFERENCES books (id),
    user_id      VARCHAR(100) NOT NULL,
    borrowed_at  TIMESTAMPTZ NOT NULL,
    returned_at  TIMESTAMPTZ
);

-- one active loan per book (single digital copy)
CREATE UNIQUE INDEX uq_borrow_records_active_book
    ON borrow_records (book_id)
    WHERE returned_at IS NULL;

-- same user cannot hold two active loans of the same book
CREATE UNIQUE INDEX uq_borrow_records_active_user_book
    ON borrow_records (user_id, book_id)
    WHERE returned_at IS NULL;
