# 📋 Backlog & Controle Ágil — FinWise Lite

## 🎯 Sprint 1: Fundação, Ciclos de Pagamento e Cartões

### [US-01] Acesso Simples com JWT
**Como** usuário, **quero** me cadastrar e fazer login com e-mail e senha **para** proteger meus cartões e ciclos.
- **Critérios de Aceite:**
  - Cadastro criptografa senha com BCrypt.
  - Login retorna JWT válido e endpoints `/api/**` exigem `Authorization: Bearer`.
- **Tasks:**
  - [ ] `T-01.1` Configurar `docker-compose.yml` com PostgreSQL 18 e validar `V1__init.sql` com Flyway.
  - [ ] `T-01.2` Criar entidade `User`, `UserRepository` e `AuthService` (register/login).
  - [ ] `T-01.3` Configurar `SecurityConfig`, `JwtService`, `JwtAuthenticationFilter` e `AuthController`.

---

### [US-02] Gestão de Ciclos de Recebimento (Salário / Vale)
**Como** usuário, **quero** cadastrar meus ciclos de entrada (ex: Salário dia 30, Vale dia 15) com um teto seguro para faturas **para** não comprometer minha reserva de emergência.
- **Critérios de Aceite:**
  - CRUD completo de ciclos (`name`, `payday`, `expectedAmount`, `cardBudgetLimit`).
  - Retorna quanto do teto já está comprometido pela soma das faturas vinculadas.
- **Tasks:**
  - [ ] `T-02.1` Criar entidade `IncomeCycle`, `IncomeCycleRepository` e DTOs (Java records).
  - [ ] `T-02.2` Implementar `IncomeCycleService` e `IncomeCycleController` (`GET`, `POST`, `PUT`, `DELETE /api/cycles`).

---

### [US-03] Gestão de Cartões e Atualização Rápida de Fatura
**Como** usuário, **quero** cadastrar meus cartões vinculados a um ciclo e lançar gastos ou pagamentos em poucos toques **para** manter as faturas atualizadas sem burocracia.
- **Critérios de Aceite:**
  - CRUD de cartões (`name`, `color`, `creditLimit`, `currentInvoice`, `closingDay`, `dueDay`, `incomeCycleId`).
  - Lançar gasto rápido soma na fatura atual; pagar fatura abate ou zera o valor.
- **Tasks:**
  - [ ] `T-03.1` Criar entidade `CreditCard`, `CreditCardRepository` e DTOs com Bean Validation.
  - [ ] `T-03.2` Implementar CRUD em `CreditCardService` e `CreditCardController` (`/api/cards`).
  - [ ] `T-03.3` Criar endpoints `PATCH /api/cards/{id}/spend` e `PATCH /api/cards/{id}/pay`.

---

## ⭐ Sprint 2: Motor de Recomendação e Alertas

### [US-04] Motor de Decisão ("Qual Cartão Usar Hoje?")
**Como** usuário, **quero** saber qual cartão usar hoje para uma compra **para** maximizar meu prazo de pagamento (melhor data) sem estourar o teto do meu salário ou vale.
- **Critérios de Aceite:**
  - Considera dias até o fechamento (*float*), limite disponível e folga no `cardBudgetLimit` do ciclo vinculado.
  - Retorna o cartão recomendado, ranking e justificativa clara em português.
- **Tasks:**
  - [ ] `T-04.1` Integrar `CardRecommendationEngine` com `CreditCardService` e expor `GET /api/cards/recommendation`.
  - [ ] `T-04.2` Criar `CardRecommendationEngineTest` (JUnit 5) cobrindo virada de mês, antes/depois do fechamento e estouro do teto do ciclo.

---

### [US-05] Alertas Proativos de Limite, Ciclo e Vencimento
**Como** usuário, **quero** receber avisos automáticos de limite alto, teto do ciclo atingido e fatura perto de vencer **para** evitar atrasos e estouro de orçamento.
- **Critérios de Aceite:**
  - Alerta de limite quando uso $\ge 80\%$ (`WARNING`) ou $\ge 95\%$ (`CRITICAL`).
  - Alerta quando faturas do ciclo ultrapassam `cardBudgetLimit`.
  - Alerta quando `dueDay` está a $\le 3$ dias e `currentInvoice > 0`.
- **Tasks:**
  - [ ] `T-05.1` Implementar `CardAlertEvaluator` no domínio e testes unitários (`CardAlertEvaluatorTest`).
  - [ ] `T-05.2` Expor `GET /api/cards/alerts` (ou incluir no endpoint resumo da home).

---

## 📱 Sprint 3: Tela Mobile ("Thumb" / Widget) & PWA

### [US-06] Tela Principal Mobile-First ("Thumb" de Recomendação)
**Como** usuário no celular, **quero** abrir o app e ver imediatamente um card grande indicando o cartão certo para hoje, os ciclos e os alertas **para** decidir na hora da compra.
- **Critérios de Aceite:**
  - Card destaque no topo com cor do cartão vencedor, justificativa e botão `+ Gasto Rápido`.
  - Barras de progresso dos ciclos de pagamento e lista de alertas ativos.
- **Tasks:**
  - [ ] `T-06.1` Configurar projeto Angular 22 standalone + Tailwind CSS + interceptors JWT.
  - [ ] `T-06.2` Criar tela de Login e tela de Cadastro rápido de Ciclos e Cartões.
  - [ ] `T-06.3` Criar tela Home mobile-first (`RecommendationThumbComponent`, `CycleBarsComponent`, `AlertsListComponent` e modal `+ Gasto Rápido`).

---

### [US-07] Instalação na Tela Inicial do Celular (PWA) e Deploy
**Como** usuário, **quero** instalar o FinWise Lite na tela inicial do smartphone **para** acessá-lo como um aplicativo nativo.
- **Critérios de Aceite:**
  - `manifest.webmanifest`, service worker e ícones configurados.
  - Aplicação publicada com HTTPS acessível pelo celular.
- **Tasks:**
  - [ ] `T-07.1` Adicionar `@angular/pwa` e validar instalação no navegador mobile.
  - [ ] `T-07.2` Configurar `Dockerfile` e publicar MVP (backend + frontend + PostgreSQL).