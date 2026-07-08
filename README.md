# Meeting Room Booking — Tech Challenge Java (Fase 1)

Sistema de reserva de salas de reuniões que resolve conflitos de agendamento, dá visibilidade de disponibilidade em tempo real e gerencia o uso dos espaços. Construído com **Java 17, Spring Boot 3, DDD e Clean Architecture**.

## Como rodar

O sistema suporta dois bancos de dados, escolhidos pelo modo de execução:

| Modo | Comando | Banco | Persistência |
|---|---|---|---|
| Desenvolvimento local | `mvn spring-boot:run` | H2 em memória | Dados zeram a cada restart |
| **Docker (recomendado)** | `docker compose up --build` | **PostgreSQL 16** em container | Dados persistem em volume |
| Testes | `mvn test` | H2 isolado | — |

No modo Docker, o compose sobe dois containers: o banco (`db`, postgres:16-alpine com healthcheck) e a aplicação (`app`, build multi-stage), já conectados entre si com o perfil `prod` ativo.

Após subir a aplicação:

| Recurso | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| H2 Console (dev) | http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:roombooking`, user `sa`) |

Na inicialização, um seeder popula o banco com 3 salas e 2 usuários de demonstração (os IDs aparecem no log).

O **Swagger UI é a interface simples do sistema**: por ele o usuário reserva salas informando data, horário e duração (início/fim), consulta disponibilidade em tempo real e gerencia reservas. Há também uma collection do Postman pronta em `postman/`.

## Levantamento de Requisitos — Event Storming

Eventos críticos identificados no processo de reserva:

```mermaid
flowchart LR
    subgraph Comandos
        C1[CriarReserva]
        C2[ReagendarReserva]
        C3[CancelarReserva]
        C4[CadastrarSala]
    end

    U([Usuário]) --> C1 & C2 & C3
    A([Administrador]) --> C4

    C1 --> AG{{Agregado: Booking}}
    AG -->|sala livre| E1(ReservaConfirmada)
    AG -->|conflito de horário| E2(ReservaRejeitada - 409)
    C2 --> AG2{{Agregado: Booking}}
    AG2 -->|sem conflito| E3(ReservaReagendada)
    C3 --> E4(ReservaCancelada)
    C4 --> E5(SalaCadastrada)

    E1 & E3 & E4 --> N[[NotificationGateway: notifica o usuário]]

    S([Scheduler a cada minuto]) --> C5[EnviarLembretes]
    C5 -->|reserva começa em até 30 min| E6(LembreteEnviado) --> N
```

Fluxos mapeados: solicitação de reserva → aprovação automática (sala livre) ou rejeição (conflito, HTTP 409); cancelamento e reagendamento com notificação de mudança de status; consulta de disponibilidade em tempo real; lembrete automático próximo ao horário da reserva.

## Arquitetura — DDD + Clean Architecture

### Bounded contexts

| Domínio | Responsabilidade | Classificação |
|---|---|---|
| **Gestão de Reservas** | Ciclo de vida da reserva e regra de conflito de horário | Core domain |
| **Gestão de Salas** | Cadastro de salas, recursos e consulta de disponibilidade | Supporting |
| **Notificações** | Comunicar mudanças de status ao usuário | Generic/Supporting |

### Modelagem do domínio

- **`Booking`** (aggregate root, core): transições de estado protegidas por métodos de comportamento (`cancel()`, `reschedule()`). Invariantes: reserva só no futuro; reserva cancelada não pode ser reagendada nem cancelada de novo.
- **`Room`** (aggregate root): nome, localização, capacidade e recursos (`Resource`). Auto-validada no construtor.
- **`User`**: identidade, email validado e papel (`USER`/`ADMIN`).
- **`Period`** (Value Object): imutável e auto-validado — nunca existe em estado inválido. Contém a regra de sobreposição (`overlaps`).
- **`AvailabilityService`** (domain service): regra central do sistema — uma sala não pode ter duas reservas confirmadas com períodos sobrepostos. Fica num único lugar.
- **Ports**: `RoomRepository`, `BookingRepository`, `UserRepository`, `NotificationGateway` — interfaces do domínio implementadas pela infraestrutura (Inversão de Dependência).

### Camadas

```
interfaces  (REST controllers, DTOs, error handler)   ── depende de ──▶ application
application (use cases, commands)                      ── depende de ──▶ domain
infrastructure (JPA, notificação, wiring Spring)       ── implementa ──▶ ports do domain
domain      (entidades, VOs, regras, ports)            ── ZERO dependência de framework
```

```
src/main/java/com/fiap/roombooking
├── domain          # puro Java: model, service, repository (ports), notification, exception
├── application     # use cases orquestrando o domínio (1 classe = 1 caso de uso)
├── infrastructure  # persistence (JPA + adapters), notification, config (beans, seeder, OpenAPI)
└── interfaces      # rest (controllers, dto, GlobalExceptionHandler)
```

### Decisões arquiteturais

1. **Domínio livre de framework** — entidades de domínio separadas das entidades JPA, com adapters fazendo o mapeamento. Custo: mais classes; benefício: regras de negócio testáveis sem Spring e persistência trocável.
2. **Conflito verificado no banco** — a checagem de sobreposição é feita por query (`startTime < :end AND endTime > :start`), com índice em `(room_id, start_time, end_time)`, evitando carregar reservas em memória.
3. **Notificação como port** — a implementação atual loga a mensagem (`LoggingNotificationGateway`). Trocar por SMTP/SES/fila exige apenas um novo adapter.
4. **Cancelamento é soft** — a reserva vai para `CANCELLED` e mantém histórico; só reservas `CONFIRMED` bloqueiam horário.
5. **Erros como RFC 7807 (Problem Details)** — 404 não encontrado, 409 conflito de reserva, 422 violação de regra de negócio, 400 payload inválido (com erros por campo).
6. **Sem autenticação nesta fase** — o usuário é identificado por `userId` no request. Spring Security/JWT é evolução natural da Fase 2 e não é requisito do enunciado.
7. **Lembretes idempotentes** — um scheduler (`BookingReminderScheduler`, infraestrutura) roda a cada minuto e delega ao `SendBookingRemindersUseCase`, que notifica reservas confirmadas começando nos próximos 30 minutos (configurável em `booking.reminders.*`). A flag `reminderSent` no agregado garante um único lembrete por reserva; reagendar zera a flag para o novo horário receber lembrete.
8. **Aprovação/rejeição síncrona** — a aprovação da reserva é automática quando a sala está livre (status `CONFIRMED`); a rejeição por conflito é o evento `ReservaRejeitada`, materializado como resposta HTTP 409, e não como status persistido. Justificativa: uma reserva rejeitada nunca chega a existir como agregado válido, o que simplifica o modelo e elimina estados mortos no banco.

## API

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/v1/rooms` | Cadastrar sala (admin) |
| GET | `/api/v1/rooms` | Listar salas |
| GET | `/api/v1/rooms/{id}` | Detalhar sala |
| PUT | `/api/v1/rooms/{id}` | Alterar sala |
| DELETE | `/api/v1/rooms/{id}` | Excluir sala (422 se houver reservas futuras) |
| GET | `/api/v1/rooms/available?start=&end=` | Salas disponíveis no período (ISO-8601) |
| POST | `/api/v1/bookings` | Criar reserva (409 se conflito) |
| GET | `/api/v1/bookings?userId=` | Listar reservas (sem filtro = visão admin) |
| GET | `/api/v1/bookings/{id}` | Detalhar reserva |
| PUT | `/api/v1/bookings/{id}` | Reagendar reserva |
| DELETE | `/api/v1/bookings/{id}` | Cancelar reserva |
| POST | `/api/v1/users` | Cadastrar usuário |
| GET | `/api/v1/users` | Listar usuários |
| GET | `/api/v1/users/{id}` | Detalhar usuário |
| PUT | `/api/v1/users/{id}` | Alterar usuário |
| DELETE | `/api/v1/users/{id}` | Excluir usuário (422 se houver reservas futuras) |

Exemplo:

```bash
# listar salas seed e pegar um roomId / userId no log de inicialização
curl http://localhost:8080/api/v1/rooms

curl -X POST http://localhost:8080/api/v1/bookings \
  -H "Content-Type: application/json" \
  -d '{"roomId":"<roomId>","userId":"<userId>","start":"2026-07-15T10:00:00","end":"2026-07-15T11:00:00"}'
```

## Testes

- **Unitários (domínio e aplicação):** `PeriodTest` (regra de sobreposição), `BookingTest` (invariantes do agregado), `AvailabilityServiceTest`, `CreateBookingUseCaseTest` (Mockito — conflito, notificação, not found), `SendBookingRemindersUseCaseTest` (lembrete único, reset ao reagendar).
- **Integração (API completa):** `BookingApiIntegrationTest` — ciclo de vida completo da reserva, conflito 409, disponibilidade refletindo reservas, reserva no passado 422, payload inválido 400. `RoomUserCrudIntegrationTest` — CRUD completo de salas e usuários, bloqueio de exclusão com reservas futuras (422), email duplicado (400).

## Stack

Java 17 · Spring Boot 3.3 · Spring Data JPA · H2 (dev/test) · PostgreSQL (prod) · springdoc-openapi · JUnit 5 + Mockito + AssertJ · Docker
