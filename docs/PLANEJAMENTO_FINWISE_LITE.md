# 🧠 FinWise Lite — Planejamento Estratégico e Arquitetural (MVP)

**Versão:** 1.0.0  
**Status:** Pronto para Execução (OpenCode)  
**Stack Principal:** Java 21 + Spring Boot 4.x + PostgreSQL 18 + Angular 22 (PWA)  

---

## 1. Visão Geral do Produto

| Item | Descrição |
| :--- | :--- |
| **Nome do Projeto** | **FinWise Lite** — Assistente Inteligente de Cartões e Ciclos |
| **Propósito** | Aplicação mobile-first (PWA) para monitorar faturas, distribuir gastos entre ciclos de recebimento (ex: Salário dia 30 e Vale dia 15), emitir alertas de limite/vencimento e indicar em tempo real **qual cartão usar hoje**. |
| **Diferencial Competitivo** | **Paycheck-to-Card Alignment (Alinhamento Ciclo-Cartão):** cruza o prazo até o fechamento da fatura (*float*) com o teto seguro de cada ciclo de pagamento (salário/vale) e o limite disponível, protegendo a reserva de emergência do usuário. |
| **UX Principal** | *"O app fala, o usuário não precisa pensar."* Um card/widget em destaque ("thumb") na tela inicial do celular responde imediatamente qual cartão usar e por quê. |

---

## 2. Stack Moderna (Java 21 + Spring Boot 4.x + Angular 22)

### Backend
* **Java 21 (LTS):** Uso de `record` para DTOs e Value Objects, `sealed interface` para resultados de domínio/alertas, *Pattern Matching*, `switch` expressions e **Virtual Threads** (`spring.threads.virtual.enabled=true`).
* **Spring Boot 4.x:**
  * **Spring Web MVC** com tratamento padronizado de erros via **RFC 9457 (`ProblemDetail`)**.
  * **Spring Data JPA** + **Hibernate 7** com `ddl-auto: validate`.
  * **Spring Security 7** stateless com JWT (HMAC-SHA256 / JJWT) e BCrypt.
  * **Spring Validation** (Jakarta Bean Validation).
  * **Spring Boot Actuator** + **Micrometer** para health checks e métricas.
  * **Springdoc OpenAPI 3** para documentação interativa da API.
* **Banco de Dados & Migrations:** **PostgreSQL 18** + **Flyway** (versionamento determinístico do schema).
* **Testes:** **JUnit 5**, **AssertJ**, **Mockito** e **Testcontainers** (`postgresql:18`) para testes de integração reais.

### Frontend
* **Angular 22:** Standalone Components (sem NgModules), **Signals** (`signal`, `computed`) para estado reativo, novo control flow (`@if`, `@for`), `OnPush` change detection e **Tailwind CSS**.
* **Mobile Experience:** **PWA (`@angular/pwa`)** para instalação direta na tela inicial do smartphone como atalho/widget em tela cheia.

---

## 3. Requisitos Funcionais (MVP Enxuto)

### 🟢 ÉPICO 1: ACESSO E SEGURANÇA
* **US-01 (Cadastro e Login):** O usuário cria conta com nome, e-mail e senha (BCrypt) e autentica via JWT stateless (`POST /api/auth/register` e `POST /api/auth/login`).

### 🔵 ÉPICO 2: CICLOS DE RECEBIMENTO E CARTÕES
* **US-02 (Ciclos de Recebimento):** O usuário cadastra suas entradas financeiras (ex: *"Salário Dia 30"*, *"Vale Dia 15"*) definindo dia do pagamento (`1..31`), valor previsto e **teto seguro para faturas (`card_budget_limit`)**.
* **US-03 (Cartões de Crédito):** CRUD de cartões com nome, cor hex, limite total, fatura atual (`current_invoice`), dia de fechamento (`closing_day`), dia de vencimento (`due_day`) e ciclo vinculado (`income_cycle_id`).
* **US-04 (Operações Rápidas de Fatura):**
  * `PATCH /api/cards/{id}/spend`: Soma rapidamente um gasto na fatura atual (sem exigir extrato detalhado no MVP).
  * `PATCH /api/cards/{id}/pay`: Abate ou zera a fatura atual após pagamento.

### ⭐ ÉPICO 3: MOTOR DE RECOMENDAÇÃO ("QUAL CARTÃO USAR HOJE?")
* **US-05 (Recomendação Inteligente):** `GET /api/cards/recommendation?amount={opcional}`
  * Filtra cartões ativos que possuem limite disponível suficiente para a compra.
  * Calcula `daysUntilClosing` (quanto maior o número de dias até o próximo fechamento, melhor a janela de compra / *float*).
  * Calcula a **saúde do ciclo de pagamento** vinculado (folga restante até o `card_budget_limit` do salário/vale).
  * Penaliza cartões cujo ciclo já estourou (ou estourará com a nova compra) o teto seguro.
  * Retorna o cartão campeão, score, ranking e **justificativa em português**.

### 🚨 ÉPICO 4: RADAR DE ALERTAS
* **US-06 (Alertas Proativos):** `GET /api/cards/alerts`
  * **Limite Crítico/Atenção:** Dispara `WARNING` quando uso do limite $\ge 80\%$ e `CRITICAL` quando $\ge 95\%$.
  * **Teto do Ciclo Estourado:** Dispara `WARNING` quando a soma das faturas vinculadas a um ciclo ultrapassa `card_budget_limit`.
  * **Vencimento Próximo:** Dispara `URGENT` quando `due_day` está a $\le 3$ dias da data atual e `current_invoice > 0`.

### 📱 ÉPICO 5: EXPERIÊNCIA MOBILE ("THUMB" / WIDGET) & PWA
* **US-07 (Tela Principal Mobile-First):**
  * **Card Destaque ("Thumb"):** Exibe no topo o cartão recomendado para hoje, justificativa em 1 linha e botão `+ Gasto Rápido`.
  * **Termômetro dos Ciclos:** Barras de progresso mostrando quanto do teto de cada pagamento (Salário / Vale) já está comprometido.
  * **Lista de Alertas e Cartões:** Visão consolidada com ações de gasto e pagamento em 2 toques.

---

## 4. Plano de Execução em 3 Sprints Curtas

### 🚀 Sprint 1: Fundação, Banco e CRUD Base
* **T-01:** Configurar `docker-compose.yml` com PostgreSQL 18 e Flyway `V1__init.sql`.
* **T-02:** Implementar Spring Security stateless + JWT (`AuthController`, `AuthService`).
* **T-03:** Implementar CRUD de `IncomeCycle` (`/api/cycles`) e `CreditCard` (`/api/cards`).
* **T-04:** Implementar `PATCH /api/cards/{id}/spend` e `PATCH /api/cards/{id}/pay`.

### ⭐ Sprint 2: Motor de Recomendação e Alertas
* **T-05:** Implementar `CardRecommendationEngine` no pacote `domain/service` (Java puro, sem acoplamento Spring).
* **T-06:** Implementar `CardAlertEvaluator` no pacote `domain/service`.
* **T-07:** Expor endpoints `GET /api/cards/recommendation` e `GET /api/cards/alerts`.
* **T-08:** Cobrir 100% do `CardRecommendationEngine` e `CardAlertEvaluator` com testes unitários JUnit 5 + AssertJ.

### 📱 Sprint 3: Frontend Angular 22 (PWA) e Deploy
* **T-09:** Criar tela de Login e Home Mobile-First com Signals (`RecommendationThumb`, `CycleBars`, `AlertsList`, `CardList`).
* **T-10:** Adicionar modal/drawer rápido para `+ Gasto` e `Pagar Fatura`.
* **T-11:** Configurar `@angular/pwa` (manifest + service worker) para instalar na tela inicial do celular.
* **T-12:** Build Docker e deploy em nuvem para uso diário e portfólio.

---

## 5. Arquitetura do Backend (`br.com.silas.finwise`)

```text
src/main/java/br/com/silas/finwise/
├── FinwiseApplication.java
├── domain/                                  # Java puro — zero imports de Spring/Jakarta Persistence
│   ├── model/
│   │   ├── User.java
│   │   ├── IncomeCycle.java
│   │   └── CreditCard.java
│   ├── service/
│   │   ├── CardRecommendationEngine.java    # Regra de ouro: melhor data + folga do ciclo
│   │   └── CardAlertEvaluator.java          # Avaliação de alertas de limite, ciclo e vencimento
│   └── exception/
│       ├── ResourceNotFoundException.java
│       └── BusinessException.java
├── application/                             # Casos de uso transacionais
│   ├── AuthService.java
│   ├── IncomeCycleService.java
│   └── CreditCardService.java
├── infrastructure/                          # Persistência, Segurança e Configs
│   ├── persistence/
│   │   ├── entity/                          # Entidades JPA separadas ou mapeadas
│   │   └── repository/
│   ├── security/
│   │   ├── SecurityConfig.java
│   │   ├── JwtProvider.java
│   │   └── JwtAuthenticationFilter.java
│   └── config/
│       └── OpenApiConfig.java
└── api/                                     # Camada REST
    ├── controller/
    │   ├── AuthController.java
    │   ├── IncomeCycleController.java
    │   └── CreditCardController.java
    ├── dto/
    │   ├── request/
    │   └── response/
    └── exception/
        └── GlobalExceptionHandler.java      # Retorna ProblemDetail (RFC 9457)
```