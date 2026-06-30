-- V1__create_coupon_and_redemption.sql
CREATE TABLE coupon (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code          VARCHAR(64)  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL,
    max_uses      INTEGER      NOT NULL CHECK (max_uses >= 1),
    current_uses  INTEGER      NOT NULL DEFAULT 0 CHECK (current_uses >= 0),
    country       VARCHAR(2)   NOT NULL,
    CONSTRAINT uq_coupon_code UNIQUE (code),
    CONSTRAINT ck_coupon_uses_within_max CHECK (current_uses <= max_uses)
);

CREATE TABLE redemption (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    coupon_id   BIGINT       NOT NULL REFERENCES coupon (id),
    user_id     VARCHAR(255) NOT NULL,
    country     VARCHAR(2)   NOT NULL,
    redeemed_at TIMESTAMPTZ  NOT NULL,
    CONSTRAINT uq_redemption_coupon_user UNIQUE (coupon_id, user_id)
);

CREATE INDEX idx_redemption_coupon ON redemption (coupon_id);
