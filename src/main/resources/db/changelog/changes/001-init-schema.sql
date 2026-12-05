--liquibase formatted sql

-- changeset d.oreh:1
CREATE TABLE quotes (
    id BIGSERIAL PRIMARY KEY,
    external_id BIGINT UNIQUE NOT NULL,
    text TEXT NOT NULL,
    rating INT,
    published_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT now()
)

--changeset d.oreh:2
CREATE TABLE telegram_users (
    id BIGSERIAL PRIMARY KEY,
    chat_id BIGINT UNIQUE NOT NULL,
    username VARCHAR(255),
    first_name VARCHAR(255),
    current_quote_id BIGINT REFERENCES quotes(id)
)