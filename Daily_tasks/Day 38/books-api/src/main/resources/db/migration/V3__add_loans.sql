ALTER TABLE books
    ADD COLUMN copies_available INT NOT NULL DEFAULT 3,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0,
    ADD CONSTRAINT chk_books_copies CHECK (copies_available >= 0);

CREATE TABLE members (
    id        INT          NOT NULL AUTO_INCREMENT,
    name      VARCHAR(100) NOT NULL,
    email     VARCHAR(100) NOT NULL,
    max_loans INT          NOT NULL DEFAULT 2,
    PRIMARY KEY (id),
    CONSTRAINT uq_members_email UNIQUE (email),
    CONSTRAINT chk_members_max_loans CHECK (max_loans BETWEEN 1 AND 10)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE loans (
    id          INT  NOT NULL AUTO_INCREMENT,
    book_id     INT  NOT NULL,
    member_id   INT  NOT NULL,
    borrowed_on DATE NOT NULL,
    returned_on DATE NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_loans_book FOREIGN KEY (book_id) REFERENCES books (id),
    CONSTRAINT fk_loans_member FOREIGN KEY (member_id) REFERENCES members (id),
    CONSTRAINT chk_loans_dates CHECK (returned_on IS NULL OR returned_on >= borrowed_on),
    INDEX idx_loans_member_open (member_id, returned_on)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
