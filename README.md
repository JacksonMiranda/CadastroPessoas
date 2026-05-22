# Attus Pessoas

## Descricao

Sistema full stack para gestao de pessoas, criado para desafio tecnico da vaga Desenvolvedor Full Stack Java & Angular/React da Attus. A funcionalidade implementada cobre login JWT, CRUD de pessoas, enderecos, alteracao de status, persistencia em banco relacional, validacoes, logs, testes e documentacao tecnica.

## Stack utilizada

- Front-end: Angular 20, TypeScript, Reactive Forms e CSS puro.
- Back-end: Java 21, Spring Boot 3.5.14, Spring Web, Spring Data JPA, Bean Validation e Spring Security.
- Banco de dados: PostgreSQL 16 com Flyway para migrations.
- Testes: JUnit 5, Mockito, Spring Boot Test, H2 em modo PostgreSQL para integracao local, Jasmine/Karma no Angular.
- Documentacao da API: Swagger/OpenAPI via springdoc e resumo em [docs/api.md](docs/api.md).

## Funcionalidade implementada

O fluxo principal e a gestao de pessoas com enderecos:

- login com usuario de desenvolvimento;
- listagem com busca por nome/CPF e filtro por status;
- criacao de pessoa com CPF valido e pelo menos um endereco;
- edicao de dados cadastrais e enderecos;
- regra de exatamente um endereco principal;
- inativacao com motivo obrigatorio;
- reativacao;
- exclusao apenas de pessoas inativas.

Usuario local criado automaticamente na inicializacao:

- usuario: `admin`
- senha: `admin123`

## Requisitos

- Java 21
- Maven 3.9+
- Node.js 24+ e npm 11+
- Docker Desktop com Docker Compose

## Como executar o projeto

### Opcao 1: Docker Compose completo

```bash
docker compose up --build
```

Acessos:

- Front-end: http://localhost:4200
- API: http://localhost:8080/api
- Swagger: http://localhost:8080/swagger-ui.html
- PostgreSQL: `localhost:5432` (`attus` / `attus` / `attus`)

Se alguma porta local ja estiver ocupada, ajuste via variavel de ambiente, por exemplo:

```bash
POSTGRES_PORT=5433 docker compose up --build
```

### Opcao 2: desenvolvimento local

Subir somente o banco:

```bash
docker compose up -d db
```

Se a porta `5432` ja estiver ocupada, suba o banco em outra porta e ajuste o `DB_URL` do back-end:

```powershell
$env:POSTGRES_PORT = "5433"
docker compose up -d db
$env:DB_URL = "jdbc:postgresql://localhost:5433/attus"
cd backend
mvn spring-boot:run
```

O back-end tambem carrega um arquivo `.env` opcional na raiz do projeto. Em Windows/PowerShell, crie `.env` a partir de [.env.example](.env.example) e ajuste `DB_URL` quando usar uma porta alternativa.

Executar o back-end:

```bash
cd backend
mvn spring-boot:run
```

Executar o front-end:

```bash
cd frontend
npm install
npm start
```

As migrations Flyway rodam automaticamente ao iniciar o back-end.

## Variaveis de ambiente

Exemplo em [.env.example](.env.example):

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `JWT_EXPIRATION_MINUTES`
- `CORS_ALLOWED_ORIGINS`: origens do front separadas por virgula, como `http://localhost:4200,http://127.0.0.1:4200`
- `POSTGRES_PORT`
- `BACKEND_PORT`
- `FRONTEND_PORT`

## Como rodar os testes

Back-end:

```bash
cd backend
mvn test
```

Front-end:

```bash
cd frontend
npm test -- --watch=false --browsers=ChromeHeadless
```

Os testes de integracao do back-end usam H2 em modo PostgreSQL para manter `mvn test` executavel sem depender do daemon Docker. O ambiente de execucao da aplicacao usa PostgreSQL real via Docker Compose.

## Documentacao da API

- Swagger: http://localhost:8080/swagger-ui.html
- Resumo tecnico dos endpoints: [docs/api.md](docs/api.md)

## Analise de incidente

A analise tecnica de incidente esta em [docs/incidente.md](docs/incidente.md).

## Nota tecnica

As decisoes, trade-offs, validacoes, logs, testes e melhorias futuras estao em [docs/nota-tecnica.md](docs/nota-tecnica.md).

## Melhorias futuras

- refresh token e controle de perfis mais granular;
- paginacao, ordenacao e filtros avancados;
- auditoria de alteracoes por usuario;
- CI/CD com build, testes e analise estatica;
- metricas e tracing distribuidos;
- monitoramento centralizado com dashboards e alertas.
