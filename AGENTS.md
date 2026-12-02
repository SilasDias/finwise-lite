# AGENTS.md — FinWise Lite

## Visão Geral
**FinWise Lite** é um SaaS minimalista e mobile-first (PWA) para controle inteligente de faturas de cartões de crédito.
O foco exclusivo do MVP é:
1. Indicar **qual cartão usar hoje** cruzando **melhor data de compra (*float* até o fechamento)** + **teto do ciclo de recebimento (salário/vale)** + **limite disponível**.
2. Emitir **alertas proativos** de limite ($\ge 80\%$ / $\ge 95\%$), teto do ciclo estourado e vencimento próximo ($\le 3$ dias).

## Stack Técnica
- **Backend:** Java 21, Spring Boot 4.x, Maven, PostgreSQL 18, Flyway, Spring Security (JWT stateless), Springdoc OpenAPI.
- **Frontend:** Angular 22 (Standalone Components, Signals, `@if`/`@for`, `OnPush`, Tailwind CSS, PWA).
- **Idioma:** Identificadores de código em inglês; mensagens de erro da API, justificativas de recomendação, alertas e textos de UI em **português (pt-BR)**.

## Gotchas do Ambiente Local
- Sempre execute comandos Maven com `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64` caso o Java padrão da máquina seja outra versão.
- Docker deve estar em execução para subir o PostgreSQL local (`docker compose up db -d`) e para testes de integração com Testcontainers.

## Regras de Arquitetura (KISS & YAGNI)
- **NÃO adicione** funcionalidades fora do escopo do MVP (sem simulador de investimentos, sem orçamento por categoria, sem parcelamento complexo, sem multi-moeda).
- **Camada `domain/` deve ser 100% Java puro:** sem anotações Spring ou JPA dentro de `domain/service`. Use `LocalDate` recebido por parâmetro para facilitar testes unitários determinísticos.
- **Recursos modernos do Java 21:**
  - Use `record` para todos os DTOs de request/response e objetos de resultado do domínio.
  - Use `sealed interface` quando modelar tipos fechados de alertas ou resultados.
  - Habilite Virtual Threads (`spring.threads.virtual.enabled=true`).
- **Padronização de Erros:** Use `ProblemDetail` (RFC 9457) no `GlobalExceptionHandler` para respostas HTTP 400, 401, 404 e 422.
- **Banco de Dados:** `spring.jpa.hibernate.ddl-auto=validate`. Toda alteração de schema deve ser feita via nova migration Flyway em `backend/src/main/resources/db/migration/V<N>__descricao.sql`. Nunca edite uma migration já aplicada.

## Comandos Úteis
- Subir banco: `docker compose up db -d`
- Testes unitários backend: `cd backend && mvn test`
- Build e verificação completa backend: `cd backend && mvn verify`
- Rodar backend (perfil dev): `cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=dev`
- Rodar frontend: `cd frontend && npm start`

## Fluxo de Trabalho
Antes de implementar qualquer tarefa, consulte `docs/PLANEJAMENTO_FINWISE_LITE.md`. Implemente uma etapa por vez, escreva testes unitários para toda regra de negócio em `domain/` e valide com `mvn test` antes de finalizar.