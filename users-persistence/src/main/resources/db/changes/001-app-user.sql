--liquibase formatted sql

-- Step 1: the users table. "user" is a reserved word in PostgreSQL, hence app_user.
--changeset kristjan:1
CREATE TABLE app_user (
    id                            UUID         PRIMARY KEY,          -- = Keycloak "sub"
    email                         VARCHAR(254) NOT NULL,             -- same limit as the contract
    first_name                    VARCHAR(80)  NOT NULL,
    last_name                     VARCHAR(80)  NOT NULL,
    role                          VARCHAR(20)  NOT NULL,             -- 'STUDENT' / 'TRAINER' / 'MANAGER' as text
    email_notifications_enabled   BOOLEAN      NOT NULL DEFAULT TRUE,
    in_app_notifications_enabled  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at                    TIMESTAMPTZ  NOT NULL,             -- time with time zone
    version                       BIGINT       NOT NULL DEFAULT 0    -- +1 on every update, becomes the ETag
);
--rollback DROP TABLE app_user;

-- Step 2: no two users with the same email, ignoring upper/lower case (backs the 409)
--changeset kristjan:2
CREATE UNIQUE INDEX app_user_email_uq ON app_user (lower(email));
--rollback DROP INDEX app_user_email_uq;