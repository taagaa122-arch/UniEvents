CREATE DATABASE IF NOT EXISTS unievents_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE unievents_db;

CREATE TABLE IF NOT EXISTS accounts (
    account_id BIGINT NOT NULL AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    PRIMARY KEY (account_id),
    CONSTRAINT uq_accounts_email UNIQUE (email),
    CONSTRAINT ck_accounts_role CHECK (role IN ('STUDENT', 'STAFF'))
);

CREATE TABLE IF NOT EXISTS activities (
    activity_id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(120) NOT NULL,
    type VARCHAR(20) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    activity_date DATE NOT NULL,
    activity_time TIME NOT NULL,
    location VARCHAR(150) NOT NULL,
    PRIMARY KEY (activity_id),
    CONSTRAINT ck_activities_type CHECK (type IN ('COURSE', 'EVENT'))
);

CREATE TABLE IF NOT EXISTS bookings (
    booking_id BIGINT NOT NULL AUTO_INCREMENT,
    account_id BIGINT NOT NULL,
    activity_id BIGINT NOT NULL,
    registered_at DATETIME(6) NOT NULL,
    PRIMARY KEY (booking_id),
    CONSTRAINT uq_bookings_account_activity UNIQUE (account_id, activity_id),
    CONSTRAINT fk_bookings_account FOREIGN KEY (account_id) REFERENCES accounts(account_id),
    CONSTRAINT fk_bookings_activity FOREIGN KEY (activity_id) REFERENCES activities(activity_id)
);
