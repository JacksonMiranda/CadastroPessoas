# Documentacao da API

Base URL local: `http://localhost:8080/api`

Autenticacao: todos os endpoints de pessoas exigem header `Authorization: Bearer <token>`.

## POST /auth/login

Autentica o usuario e retorna um token JWT.

Payload:

```json
{
  "username": "admin",
  "password": "admin123"
}
```

Resposta 200:

```json
{
  "token": "jwt-token",
  "expiresInMinutes": 120
}
```

Erros:

- 400: campos obrigatorios ausentes.
- 401: credenciais invalidas.

## GET /pessoas

Lista pessoas cadastradas. Permite filtros opcionais.

Query params:

- `status`: `ATIVO` ou `INATIVO`.
- `q`: busca por nome ou CPF.

Resposta 200:

```json
[
  {
    "id": "4f8b7b79-1d6f-4f0d-9a87-bf257c93f7a1",
    "nome": "Maria Silva",
    "cpf": "52998224725",
    "email": "maria.silva@example.com",
    "dataNascimento": "1990-05-12",
    "status": "ATIVO",
    "enderecos": [
      {
        "id": "63e59d59-a511-41b8-aa55-02bbcc722a4e",
        "cep": "01001000",
        "logradouro": "Praca da Se",
        "numero": "100",
        "complemento": null,
        "bairro": "Se",
        "cidade": "Sao Paulo",
        "uf": "SP",
        "principal": true
      }
    ],
    "criadoEm": "2026-05-21T10:00:00Z",
    "atualizadoEm": "2026-05-21T10:00:00Z"
  }
]
```

## GET /pessoas/{id}

Busca uma pessoa por id, incluindo enderecos.

Resposta 200: mesmo formato de pessoa retornado na listagem.

Erros:

- 400: UUID invalido.
- 404: pessoa nao encontrada.

## POST /pessoas

Cria uma pessoa ativa.

Payload:

```json
{
  "nome": "Joao Silva",
  "cpf": "39053344705",
  "email": "joao.silva@example.com",
  "dataNascimento": "1991-01-10",
  "enderecos": [
    {
      "cep": "01001000",
      "logradouro": "Praca da Se",
      "numero": "100",
      "complemento": null,
      "bairro": "Se",
      "cidade": "Sao Paulo",
      "uf": "SP",
      "principal": true
    }
  ]
}
```

Resposta 201: pessoa criada.

Regras de negocio:

- CPF deve ser valido pelos digitos verificadores.
- CPF deve ser unico.
- CPF e persistido somente com numeros.
- Deve existir pelo menos um endereco.
- Deve existir exatamente um endereco principal.
- CEP deve conter 8 digitos.
- UF deve ser uma unidade federativa brasileira valida.

Erros:

- 400: payload invalido.
- 409: CPF duplicado ou conflito de persistencia.
- 422: regra de negocio violada.

## PUT /pessoas/{id}

Atualiza dados cadastrais e enderecos. O CPF nao e aceito no payload de edicao e permanece imutavel.

Payload:

```json
{
  "nome": "Joao Atualizado",
  "email": "joao.atualizado@example.com",
  "dataNascimento": "1991-01-10",
  "enderecos": [
    {
      "cep": "20040002",
      "logradouro": "Rua da Assembleia",
      "numero": "10",
      "complemento": null,
      "bairro": "Centro",
      "cidade": "Rio de Janeiro",
      "uf": "RJ",
      "principal": true
    }
  ]
}
```

Resposta 200: pessoa atualizada.

Erros: 400, 404, 409 ou 422 conforme validacao/regra violada.

## PATCH /pessoas/{id}/status

Altera o status da pessoa.

Payload para inativar:

```json
{
  "status": "INATIVO",
  "motivo": "Cadastro duplicado"
}
```

Payload para reativar:

```json
{
  "status": "ATIVO"
}
```

Resposta 200: pessoa com status atualizado.

Regra de negocio:

- `motivo` e obrigatorio quando o status solicitado for `INATIVO`.

Erros:

- 400: status invalido.
- 404: pessoa nao encontrada.
- 422: motivo ausente ao inativar.

## DELETE /pessoas/{id}

Remove uma pessoa inativa.

Resposta 204: removida com sucesso.

Regra de negocio:

- Pessoas ativas nao podem ser excluidas diretamente; devem ser inativadas primeiro.

Erros:

- 404: pessoa nao encontrada.
- 422: pessoa ainda ativa.

## Padrao de erro

```json
{
  "timestamp": "2026-05-21T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Dados invalidos",
  "path": "/api/pessoas",
  "fields": [
    {
      "field": "cpf",
      "message": "CPF invalido"
    }
  ]
}
```
