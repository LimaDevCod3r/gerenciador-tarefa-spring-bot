# Task Manager API

API RESTful para gerenciamento de tarefas com autenticação JWT, controle de times e permissões baseadas em cargos.

## Tecnologias

- Java 21
- Spring Boot 4.0
- Spring Security + JWT (Auth0 java-jwt)
- Spring Data JPA
- MySQL
- Flyway
- Lombok

## Pré-requisitos

- Java 21+
- Maven 3.9+
- MySQL 8+

## Configuração

1. Crie o banco de dados:
```sql
CREATE DATABASE task_manager_db;
```

2. Configure as variáveis de ambiente ou edite `src/main/resources/application-dev.yaml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/task_manager_db
    username: root
    password: sua_senha

jwt:
  secret: sua-chave-secreta-muito-longa
  expiration-hours: 2
```

3. Rode a aplicação:
```bash
mvn spring-boot:run
```

## Autenticação

### Registro
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"dev","email":"dev@email.com","password":"123456"}'
```

### Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"dev","password":"123456"}'
```

Todos os endpoints protegidos exigem o token no header:
```
Authorization: Bearer <token>
```

## Regras de Negócio

### Cargos (Roles)
- **SENIOR**: Cria/deleta tasks, gerencia times, delega tarefas
- **JUNIOR**: Aceita/recusa tarefas atribuídas
- **INTERN**: Aceita/recusa tarefas atribuídas

### Tasks por Cargo (simultâneas em IN_PROGRESS)

| Cargo   | Máximo |
|---------|--------|
| SENIOR  | 3 qualquer dificuldade |
| JUNIOR  | 1 EASY + 1 MEDIUM |
| INTERN  | 1 EASY |

### Validações de Prioridade

| Prioridade | `due_date` |
|------------|-----------|
| LOW        | Opcional |
| MEDIUM     | Obrigatório |
| HIGH       | Obrigatório + máximo 7 dias |

### Transição de Status
Nenhuma task pode ir de `PENDING` direto para `COMPLETED`. O fluxo obrigatório é:
```
PENDING → IN_PROGRESS → COMPLETED
```

### Teams
- Mínimo de 2 SENIOR por time
- Máximo de 4 JUNIOR por time
- Máximo de 2 INTERN por time
- Ao deletar um time, todas as tasks associadas são removidas

## Endpoints

### Auth
| Método | Endpoint | Acesso | Descrição |
|--------|----------|--------|-----------|
| POST | `/auth/register` | Público | Registrar usuário (cargo JUNIOR) |
| POST | `/auth/login` | Público | Login |

### Tasks
| Método | Endpoint | Acesso | Descrição |
|--------|----------|--------|-----------|
| POST | `/task` | SENIOR | Criar task |
| GET | `/task` | Autenticado | Listar tasks (ordenadas por prioridade) |
| GET | `/task/{id}` | Autenticado | Buscar task por ID |
| PATCH | `/task/{id}` | Autenticado | Atualizar título/descrição |
| DELETE | `/task/{id}` | SENIOR | Deletar task |
| PATCH | `/task/{id}/priority` | SENIOR | Atualizar prioridade |
| PATCH | `/task/{id}/status` | Autenticado | Atualizar status |
| PATCH | `/task/{id}/assign` | SENIOR | Delegar task para usuário |
| PATCH | `/task/{id}/accept` | Autenticado | Aceitar task atribuída |
| PATCH | `/task/{id}/decline` | Autenticado | Recusar task atribuída |

### Teams
| Método | Endpoint | Acesso | Descrição |
|--------|----------|--------|-----------|
| POST | `/team` | SENIOR | Criar time |
| DELETE | `/team/{id}` | SENIOR | Deletar time |
| GET | `/team/{id}/members` | Autenticado | Listar membros do time |

## Exemplos de Uso

### Criar uma task (SENIOR)
```bash
curl -X POST http://localhost:8080/task \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"title":"Implementar feature X","priority":"HIGH","difficulty":"MEDIUM","dueDate":"2026-04-15"}'
```

### Delegar task para um usuário (SENIOR)
```bash
curl -X PATCH http://localhost:8080/task/1/assign \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"assigneeId": 5}'
```

### Aceitar task atribuída
```bash
curl -X PATCH http://localhost:8080/task/1/accept \
  -H "Authorization: Bearer <token>"
```

### Criar um time (SENIOR)
```bash
curl -X POST http://localhost:8080/team \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"name":"Time Backend","members":[{"userId":1,"roleInTeam":"SENIOR"},{"userId":2,"roleInTeam":"SENIOR"},{"userId":3,"roleInTeam":"JUNIOR"}]}'
```

## Estrutura do Projeto

```
src/main/java/com/limadevcoder/task_manager_api/
├── config/           # Configurações externas (DataSeeder)
├── controller/       # Endpoints REST
├── domain/
│   ├── enums/        # Enumeradores (Role, TaskPriority, TaskStatus, TaskDifficulty)
│   └── model/        # Entidades JPA
├── dto/
│   ├── request/      # DTOs de requisição
│   └── response/     # DTOs de resposta
├── exception/        # Tratamento global de erros
├── mapper/           # Conversão entre entity e DTO
├── repository/       # Interfaces JPA
├── security/         # SecurityConfig, JwtService
└── service/          # Regras de negócio
```

## Status das Tasks

- `PENDING` → Aguardando início
- `IN_PROGRESS` → Em andamento
- `COMPLETED` → Concluída

## Dificuldade das Tasks

- `EASY` → Fácil
- `MEDIUM` → Médio
- `HARD` → Difícil

## Licença

MIT