CREATE TABLE tb_user (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Novo: Ciclos de Recebimento (Ex: "Salário Dia 30 - R$ 2.800" e "Vale Dia 15 - R$ 2.200")
CREATE TABLE tb_income_cycle (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES tb_user(id) ON DELETE CASCADE,
    name VARCHAR(60) NOT NULL,             -- Ex: "Pagamento Mensal", "Vale Quinzenal"
    payday INT NOT NULL CHECK (payday BETWEEN 1 AND 31),
    expected_amount DECIMAL(15,2) NOT NULL,
    card_budget_limit DECIMAL(15,2) NOT NULL -- Teto seguro para faturas neste ciclo (Ex: R$ 1.200)
);

CREATE TABLE tb_credit_card (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES tb_user(id) ON DELETE CASCADE,
    income_cycle_id BIGINT REFERENCES tb_income_cycle(id) ON DELETE SET NULL, -- Vínculo com o pagamento que quita este cartão
    name VARCHAR(80) NOT NULL,
    color VARCHAR(7) DEFAULT '#1E293B',
    credit_limit DECIMAL(15,2) NOT NULL,
    current_invoice DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    closing_day INT NOT NULL CHECK (closing_day BETWEEN 1 AND 31),
    due_day INT NOT NULL CHECK (due_day BETWEEN 1 AND 31),
    cashback_rate DECIMAL(5,2) DEFAULT 0.00, -- % geral ou destaque (opcional)
    highlight_category VARCHAR(50),          -- Ex: "Farmácia", "Supermercado" (opcional)
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);