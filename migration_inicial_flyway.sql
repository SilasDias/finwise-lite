CREATE TABLE tb_user (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tb_income_cycle (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES tb_user(id) ON DELETE CASCADE,
    name VARCHAR(80) NOT NULL,
    payday INT NOT NULL CHECK (payday BETWEEN 1 AND 31),
    expected_amount NUMERIC(15, 2) NOT NULL CHECK (expected_amount >= 0),
    card_budget_limit NUMERIC(15, 2) NOT NULL CHECK (card_budget_limit >= 0),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tb_credit_card (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES tb_user(id) ON DELETE CASCADE,
    income_cycle_id BIGINT REFERENCES tb_income_cycle(id) ON DELETE SET NULL,
    name VARCHAR(80) NOT NULL,
    color VARCHAR(7) NOT NULL DEFAULT '#1E293B',
    credit_limit NUMERIC(15, 2) NOT NULL CHECK (credit_limit > 0),
    current_invoice NUMERIC(15, 2) NOT NULL DEFAULT 0.00 CHECK (current_invoice >= 0),
    closing_day INT NOT NULL CHECK (closing_day BETWEEN 1 AND 31),
    due_day INT NOT NULL CHECK (due_day BETWEEN 1 AND 31),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_income_cycle_user_id ON tb_income_cycle(user_id);
CREATE INDEX idx_credit_card_user_id ON tb_credit_card(user_id);
CREATE INDEX idx_credit_card_cycle_id ON tb_credit_card(income_cycle_id);