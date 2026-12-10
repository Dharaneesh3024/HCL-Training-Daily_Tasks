DROP DATABASE IF EXISTS course_enrollment_db;
CREATE DATABASE course_enrollment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE course_enrollment_db;

CREATE TABLE student (
    student_id      INT          NOT NULL AUTO_INCREMENT,
    student_name    VARCHAR(100) NOT NULL,
    department      VARCHAR(50)  NOT NULL,
    email           VARCHAR(100) NOT NULL,
    admission_date  DATE         NOT NULL,
    PRIMARY KEY (student_id),
    CONSTRAINT uq_student_email UNIQUE (email),
    CONSTRAINT chk_student_email CHECK (email LIKE '%_@_%._%')
) ENGINE = InnoDB;

CREATE TABLE course (
    course_id    INT           NOT NULL AUTO_INCREMENT,
    course_name  VARCHAR(100)  NOT NULL,
    category     VARCHAR(50)   NOT NULL,
    course_fee   DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (course_id),
    CONSTRAINT uq_course_name UNIQUE (course_name),
    CONSTRAINT chk_course_fee CHECK (course_fee > 0)
) ENGINE = InnoDB;

CREATE TABLE enrollment (
    enrollment_id    INT         NOT NULL AUTO_INCREMENT,
    student_id       INT         NOT NULL,
    course_id        INT         NOT NULL,
    enrollment_date  DATE        NOT NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'ENROLLED',
    PRIMARY KEY (enrollment_id),
    CONSTRAINT uq_enrollment_course_student UNIQUE (course_id, student_id),
    CONSTRAINT chk_enrollment_status CHECK (status IN ('ENROLLED', 'COMPLETED', 'DROPPED')),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES student (student_id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES course (course_id)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB;

CREATE TABLE payment (
    payment_id      INT           NOT NULL AUTO_INCREMENT,
    enrollment_id   INT           NOT NULL,
    amount          DECIMAL(10,2) NOT NULL,
    payment_date    DATE          NOT NULL,
    payment_status  VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    PRIMARY KEY (payment_id),
    CONSTRAINT chk_payment_amount CHECK (amount > 0),
    CONSTRAINT chk_payment_status CHECK (payment_status IN ('SUCCESS', 'PENDING', 'FAILED')),
    CONSTRAINT fk_payment_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollment (enrollment_id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE = InnoDB;
