USE library_db;
CREATE TABLE IF NOT EXISTS category (
                                        category_id  BIGSERIAL PRIMARY KEY,
                                        name         VARCHAR(64) NOT NULL UNIQUE
    );

CREATE TABLE IF NOT EXISTS book (
                                    book_id      BIGSERIAL PRIMARY KEY,
                                    isbn         VARCHAR(20)  NOT NULL UNIQUE,
    title        VARCHAR(256) NOT NULL,
    author       VARCHAR(128) NOT NULL,
    publisher    VARCHAR(128),
    publish_date DATE,
    category_id  BIGINT NOT NULL,
    CONSTRAINT fk_book_category FOREIGN KEY (category_id) REFERENCES category(category_id)
    );

CREATE TABLE IF NOT EXISTS book_copy (
                                         copy_id   BIGSERIAL PRIMARY KEY,
                                         book_id   BIGINT NOT NULL,
                                         status    VARCHAR(16) NOT NULL DEFAULT 'available',
    CONSTRAINT fk_copy_book FOREIGN KEY (book_id) REFERENCES book(book_id),
    CONSTRAINT ck_copy_status CHECK (status IN ('available', 'borrowed', 'lost'))
    );

CREATE TABLE IF NOT EXISTS app_user (
                                        user_id       BIGSERIAL PRIMARY KEY,
                                        username      VARCHAR(32)  NOT NULL UNIQUE,
    password_hash VARCHAR(128) NOT NULL,
    is_admin      BOOLEAN NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS loan (
                                    loan_id     BIGSERIAL PRIMARY KEY,
                                    copy_id     BIGINT NOT NULL,
                                    user_id     BIGINT NOT NULL,
                                    loan_date   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    due_date    TIMESTAMP NOT NULL,
                                    return_date TIMESTAMP,
                                    status      VARCHAR(16) NOT NULL DEFAULT 'ongoing',
    CONSTRAINT fk_loan_copy FOREIGN KEY (copy_id) REFERENCES book_copy(copy_id),
    CONSTRAINT fk_loan_user FOREIGN KEY (user_id) REFERENCES app_user(user_id)
    );