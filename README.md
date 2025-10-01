# Credit Limit API

API REST para gerenciar limites de crédito de clientes. Inclui regras de negócio, histórico de alterações, autenticação JWT e paginação.

## 🚀 Rodando em 1 comando (recomendado)
Pré-requisito: Docker Desktop instalado.

```bash
docker compose up --build
# API: http://localhost:8080
# Swagger: http://localhost:8080/swagger-ui.html
```

Windows (atalho):
```powershell
./start.ps1
# Verifica Docker, sobe os containers e abre o Swagger
```

Para parar:
```bash
docker compose down
```

## 🔧 Rodando sem Docker (dev)
1) Suba apenas o banco via Docker:
```bash
docker compose up -d db
```
2) Rode a API localmente (escolha 1):
```bash
mvn spring-boot:run
# ou
# gradle bootRun -x test
```

## 🔐 Autenticação
- JWT stateless (Spring Security).
- Endpoints:
  - POST `/auth/login` → body: `{ "username": string, "password": string }`
  - POST `/auth/refresh` → body: `{ "refreshToken": string }`
- Resposta (login/refresh):
```json
{ "accessToken": "...", "refreshToken": "...", "roles": ["USER", "CREDIT_LIMIT_ADMIN"] }
```
- Envie `Authorization: Bearer <accessToken>` em todas as rotas protegidas.
- Usuários seed:
  - admin/admin → roles: CREDIT_LIMIT_ADMIN, USER
  - user/user → roles: USER

## 📚 Endpoints principais
- GET `/api/v1/credit-limit/{customerId}`
  - Retorna número (limite atual).
- GET `/api/v1/credit-limit/{customerId}/info`
  - Retorna: `{ customerId, creditLimit, isVip, vipMinLimit }`.
  - Use no frontend para validar mínimo quando `isVip=true`.
- PUT `/api/v1/credit-limit/{customerId}` (exige role `CREDIT_LIMIT_ADMIN`)
  - Body: `{ "newLimit": number, "changedBy": string }`
  - Retorna: `{ customerId, creditLimit, isVip }`
- GET `/api/v1/credit-limit/{customerId}/history`
  - Query params: `page`, `size`, `sort` (ex.: `changedAt,desc`)
  - Retorna paginação do Spring (`content`, `number`, `size`, `totalElements`, `totalPages`)

Swagger UI: `http://localhost:8080/swagger-ui.html`

## 🧠 Regras de negócio
- Limite não pode ser negativo.
- Apenas `CREDIT_LIMIT_ADMIN` pode atualizar limite.
- Clientes VIP precisam respeitar **mínimo configurado** (`vipMinLimit`).
- Toda atualização gera histórico com `oldLimit`, `newLimit`, `changedBy`, `changedAt`.

## 🧾 Erros (JSON)
- 401 (não autenticado)
```json
{ "message": "Não autenticado" }
```
- 403 (sem permissão)
```json
{ "message": "Usuário não tem permissão para esta ação" }
```
- 400 (regra/validação)
```json
{ "message": "<detalhe>" }
```
- 400 (Bean Validation)
```json
{ "message": "Erro de validação", "errors": { "campo": "mensagem" } }
```

## 🌐 CORS
- Origens liberadas: `http://localhost:5173` e `http://127.0.0.1:5173` (Vite padrão).
- Métodos: GET, POST, PUT, PATCH, DELETE, OPTIONS.
- `allowCredentials` habilitado.

## ⚙️ Configuração
Arquivo: `src/main/resources/application.properties`
- SQL Server (docker-compose sobe automaticamente).
- VIP mínimo (ajuste conforme necessário):
```properties
app.vip-min-limit=1000.00
```
- JWT (defina segredo via variável de ambiente em produção):
```properties
app.jwt.access-ttl-seconds=900
app.jwt.refresh-ttl-seconds=2592000
```

## 🗂️ Estrutura (resumo)
```
src/main/java/br/com/testejavasuitpay/creditlimit/
├─ config/      (Security, CORS, Seed)
├─ controller/  (AuthController, CreditLimitController)
├─ domain/      (Customer, CreditLimitHistory, UserAccount)
├─ dto/         (CreditLimitDtos)
├─ errors/      (GlobalExceptionHandler)
├─ repository/  (CustomerRepository, CreditLimitHistoryRepository, UserAccountRepository)
├─ security/    (JwtService, JwtAuthenticationFilter)
└─ service/     (CreditLimitService, AuthService)
```

## ✅ Tecnologias
- Java 17, Spring Boot 3 (Web, Security, Data JPA, Validation)
- SQL Server (mssql-jdbc)
- JWT (jjwt)
- Lombok, SpringDoc (Swagger)
- Maven e Gradle (ambos disponíveis)

---
Dica: para testar rapidamente, faça login no Swagger (POST `/auth/login`), copie o `accessToken` e use o botão “Authorize” com `Bearer <token>` para chamar os endpoints protegidos.

