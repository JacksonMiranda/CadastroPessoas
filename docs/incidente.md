# Analise de Incidente

Este cenario e simulado para fins do desafio tecnico, pois o repositorio inicial estava vazio e nao continha logs reais de producao.

## 1. Resumo do incidente

O sistema apresentou erro recorrente 500 durante a atualizacao de pessoas com mais de um endereco. O problema ocorria quando duas entradas chegavam marcadas como endereco principal no mesmo payload.

## 2. Evidencias nos logs

Trechos representativos:

```text
2026-05-21 09:42:17.102 INFO  [7f3b] PessoaService - [PessoaService] Updating pessoa id=4f8b7b79-1d6f-4f0d-9a87-bf257c93f7a1
2026-05-21 09:42:17.188 ERROR [7f3b] GlobalExceptionHandler - [GlobalExceptionHandler] Data integrity violation path=/api/pessoas/4f8b7b79-1d6f-4f0d-9a87-bf257c93f7a1
org.postgresql.util.PSQLException: ERROR: duplicate key value violates unique constraint "uq_enderecos_principal_por_pessoa"
Detail: Key (pessoa_id)=(4f8b7b79-1d6f-4f0d-9a87-bf257c93f7a1) already exists.
```

Padroes observados:

- a falha se concentrava em `PUT /api/pessoas/{id}`;
- o erro era de integridade no banco;
- o identificador da pessoa se repetia em tentativas de atualizacao concorrentes ou payloads malformados;
- nao havia indicacao clara para o usuario sobre a regra de endereco principal.

## 3. Impacto

- Usuario nao conseguia concluir a edicao da pessoa.
- A API retornava 500, dificultando acao corretiva pelo front-end.
- Logs continham stack trace tecnico, mas nao apontavam a regra de negocio violada.
- Suporte precisava analisar banco/logs para entender o motivo.

## 4. Hipotese de causa raiz

A causa raiz provavel era a ausencia de validacao explicita no front-end e no back-end para garantir exatamente um endereco principal por pessoa antes da persistencia. O banco possuia ou passou a possuir um indice unico parcial para proteger a integridade, mas a API deixava a violacao chegar ate a camada de persistencia e retornava erro generico.

## 5. Correcao recomendada

- Validar no front-end que somente um endereco esteja marcado como principal.
- Validar no back-end que exista exatamente um endereco principal.
- Retornar erro 422 para regra de negocio violada.
- Manter o indice unico parcial no banco como protecao final de consistencia.
- Registrar log de validacao com `pessoaId`, `principalCount` e `correlationId`.
- Tratar `DataIntegrityViolationException` como conflito controlado, sem expor detalhes internos ao usuario.

## 6. Medidas preventivas

- Teste unitario no service para payload sem endereco principal ou com multiplos principais.
- Teste de integracao para POST/PUT de pessoa com enderecos.
- Validador visual no formulario para orientar o usuario antes do envio.
- Logs padronizados com `correlationId`.
- Checklist de regras de negocio obrigatorias antes de criar migrations com constraints.
- Alertas para aumento de respostas 409/422/500 por rota.

## 7. Melhorias futuras

- Auditoria de alteracoes em enderecos.
- Evento de dominio para mudanca de endereco principal.
- Métrica especifica de violacoes de regra de negocio por tipo.
- Dashboards em Kibana por rota, status HTTP e correlationId.
- Teste de concorrencia para atualizacoes simultaneas do mesmo cadastro.
