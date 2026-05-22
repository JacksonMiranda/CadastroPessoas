# Nota Tecnica

## 1. Decisoes tecnicas

- Back-end em Java 21 e Spring Boot 3.3 por aderencia direta a vaga.
- Front-end em Angular por ser uma das stacks citadas e demonstrar bom uso de Reactive Forms.
- PostgreSQL 16 com Flyway para manter schema versionado.
- UUID como identificador para facilitar evolucao para ambientes distribuidos.
- JWT simples e stateless para proteger endpoints sem ampliar demais o escopo.
- Swagger/OpenAPI para documentacao navegavel dos endpoints.
- H2 em modo PostgreSQL nos testes de integracao para manter `mvn test` portavel; runtime local continua usando PostgreSQL real.

## 2. Trade-offs

- Nao foi implementado refresh token, RBAC granular ou cadastro de usuarios para manter foco na funcionalidade principal.
- A listagem nao possui paginacao porque o escopo do desafio prioriza fluxo completo e validacoes. A paginacao e uma melhoria natural.
- O front-end usa CSS puro em vez de biblioteca visual para reduzir dependencias e deixar a entrega mais objetiva.
- Os testes de integracao usam H2 por estabilidade local. Em um ambiente de CI maduro, um perfil adicional com Testcontainers/PostgreSQL seria recomendado.

## 3. Validacoes

Front-end:

- campos obrigatorios;
- formato de e-mail;
- CPF valido por digitos verificadores;
- CEP com 8 digitos;
- UF brasileira valida;
- ao menos um endereco;
- exatamente um endereco principal;
- motivo solicitado ao inativar pessoa.

Back-end:

- Bean Validation nos DTOs;
- CPF valido e normalizado;
- CPF unico;
- CPF imutavel na edicao;
- UF valida;
- exatamente um endereco principal;
- motivo obrigatorio para inativacao;
- exclusao bloqueada para pessoa ativa;
- constraints e indice unico parcial no banco.

## 4. Logs e diagnostico

Foram adicionados logs no `PessoaService`, `AuthService`, `GlobalExceptionHandler`, `BootstrapDataConfig` e filtro de `correlationId`.

Os logs registram:

- inicio e sucesso de criacao/edicao;
- falha por CPF duplicado;
- falhas de validacao relevantes;
- alteracao de status;
- bloqueio de exclusao;
- login solicitado/sucesso/falha;
- erros de integridade e excecoes inesperadas.

O CPF e mascarado nos logs para evitar exposicao de dado sensivel.

## 5. Testes

Back-end:

- `CpfValidatorTest`: CPF valido, digito invalido e digitos repetidos.
- `PessoaServiceTest`: criacao valida, CPF duplicado, endereco principal obrigatorio, motivo para inativacao, bloqueio de exclusao ativa e edicao sem alterar CPF.
- `AuthControllerIntegrationTest`: login valido, login invalido e bloqueio sem token.
- `PessoaControllerIntegrationTest`: fluxo completo de criar, buscar, editar, bloquear delete ativo, inativar e excluir; CPF invalido; listagem.

Front-end:

- `PessoaService` com chamadas HTTP principais.
- `PessoaFormComponent` bloqueando CPF invalido.
- `PessoaListComponent` renderizando dados e empty state.
- `App` renderizando layout raiz.

## 6. Melhorias futuras

- Autenticacao com refresh token e expiracao tratada de forma mais rica no front-end.
- Autorizacao por perfis.
- Paginacao e ordenacao server-side.
- Filtros avancados por cidade, UF e periodo de criacao.
- Auditoria de alteracoes.
- Observabilidade com metricas, traces e dashboards.
- CI/CD com build, testes, lint e analise de cobertura.
- Tratamento de erros com codigos de dominio estaveis.
- Perfil de testes com Testcontainers/PostgreSQL em CI.
