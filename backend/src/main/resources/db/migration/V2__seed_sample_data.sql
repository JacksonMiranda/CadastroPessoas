insert into pessoas (id, nome, cpf, email, data_nascimento, status, criado_em, atualizado_em)
values (
    '4f8b7b79-1d6f-4f0d-9a87-bf257c93f7a1',
    'Maria Silva',
    '52998224725',
    'maria.silva@example.com',
    date '1990-05-12',
    'ATIVO',
    now(),
    now()
) on conflict (cpf) do nothing;

insert into enderecos (id, pessoa_id, cep, logradouro, numero, complemento, bairro, cidade, uf, principal)
values (
    '63e59d59-a511-41b8-aa55-02bbcc722a4e',
    '4f8b7b79-1d6f-4f0d-9a87-bf257c93f7a1',
    '01001000',
    'Praca da Se',
    '100',
    null,
    'Se',
    'Sao Paulo',
    'SP',
    true
) on conflict (id) do nothing;
