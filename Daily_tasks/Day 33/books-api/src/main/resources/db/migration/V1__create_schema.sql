CREATE TABLE authors (
    id    INT          NOT NULL AUTO_INCREMENT,
    name  VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_authors_name (name)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE books (
    id              INT          NOT NULL AUTO_INCREMENT,
    title           VARCHAR(150) NOT NULL,
    author_id       INT          NOT NULL,
    isbn            VARCHAR(20)  NOT NULL,
    published_year  INT          NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uq_books_isbn (isbn),
    CONSTRAINT chk_books_year CHECK (published_year BETWEEN 1450 AND 2100),
    CONSTRAINT fk_books_author FOREIGN KEY (author_id) REFERENCES authors (id)
) DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_books_author ON books (author_id);
CREATE INDEX idx_books_year ON books (published_year);
