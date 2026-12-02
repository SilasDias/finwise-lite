# Especificação MVP — FinWise: Motor Inteligente de Cartões & Ciclos

## 1. Visão do Produto
Aplicação web mobile-first (PWA) para controle de faturas e decisão em tempo real de qual cartão de crédito utilizar no dia, baseada em:
1. **Janela de Fechamento (Melhor Data):** Maximizar o prazo até o vencimento (*float*).
2. **Equilíbrio por Ciclo de Recebimento:** Distribuir faturas entre datas de pagamento (ex: Salário dia 30 e Vale dia 15) respeitando um teto seguro por ciclo, protegendo a reserva de emergência.
3. **Alertas Proativos:** Aviso de limite crítico (>80%) e proximidade de vencimento (<= 3 dias).

## 2. Requisitos Funcionais (MVP)

### RF-01: Gestão de Ciclos de Recebimento (`tb_income_cycle`)
- O usuário pode cadastrar seus ciclos de entrada (ex: "Salário Dia 30", "Vale Dia 15") informando: nome, dia do recebimento (1-31), valor previsto e **teto máximo comprometido com faturas (`card_budget_limit`)**.

### RF-02: Gestão de Cartões de Crédito (`tb_credit_card`)
- CRUD de cartões com: nome, cor hex, limite total, valor da fatura atual (`current_invoice`), dia de fechamento (`closing_day`), dia de vencimento (`due_day`), ciclo de recebimento vinculado (`income_cycle_id`), e opcionalmente taxa de cashback / categoria destaque.
- Ação rápida de **"Lançar Gasto"** (`PATCH /api/cards/{id}/spend`) que apenas soma um valor à `current_invoice` (sem exigir extrato detalhado no MVP) e **"Pagar Fatura"** (`PATCH /api/cards/{id}/pay`) que zera ou abate a fatura.

### RF-03: Motor de Recomendação ("Qual cartão usar hoje?")
- Endpoint: `GET /api/cards/recommendation?amount={valorOpcional}&category={categoriaOpcional}`
- **Algoritmo de Decisão (Domain Service puro):**
  1. Filtra cartões ativos cujo limite disponível (`credit_limit - current_invoice`) comporta o `amount` (se informado).
  2. Calcula `daysUntilClosing` a partir da data atual (`LocalDate.now()`):
     - Se `hoje == closing_day`, a fatura fecha hoje (dependendo do horário/banco, considerar 0 dias; a partir de `closing_day + 1`, entra no próximo ciclo com ~30 dias de prazo).
     - Quanto maior o `daysUntilClosing` (ex: 25 a 30 dias), melhor o prazo (*float*).
  3. Verifica a saúde do **Ciclo de Recebimento** vinculado ao cartão:
     - Soma `current_invoice` de todos os cartões vinculados àquele ciclo.
     - Penaliza no score cartões cujo ciclo já ultrapassou (ou ultrapassará com a compra) o `card_budget_limit`.
  4. Bônus de Cashback/Categoria: Se `category` bater com `highlight_category`, adiciona bônus ao score.
  5. Retorna o ranking de cartões com:
     - `recommendedCard` (o campeão)
     - `reason` (frase explicativa em pt-BR, ex: *"Fatura fechou há 2 dias (28 dias de prazo) e seu Vale do dia 15 ainda tem R$ 800 de folga."*)
     - `nextSwitchDate` (data em que outro cartão passará a ser mais vantajoso).

### RF-04: Painel de Alertas
- Endpoint: `GET /api/cards/alerts` (ou integrado ao resumo da home)
- Gera alertas automáticos quando:
  - **Limite do Cartão >= 80%** utilizado (`WARNING`) ou **>= 95%** (`CRITICAL`).
  - **Teto do Ciclo de Recebimento estourado** (soma das faturas vinculadas > `card_budget_limit`).
  - **Vencimento Próximo:** `due_day` está a **3 dias ou menos** da data atual e `current_invoice > 0`.

### RF-05: Interface Mobile-First (PWA)
- Tela inicial focada em ação imediata:
  - **Card Destaque (Thumb/Widget):** Exibe o cartão recomendado para hoje, motivo claro e botão `+ Gasto Rápido`.
  - **Resumo por Ciclo de Pagamento:** Barras de progresso mostrando quanto do teto do Salário (dia 30) e do Vale (dia 15) já está comprometido em faturas.
  - **Lista de Cartões & Alertas:** Visualização limpa de cada cartão, data de fechamento/vencimento e alertas ativos.