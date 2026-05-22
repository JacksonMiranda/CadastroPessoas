create table usuarios (
    id uuid primary key,
    username varchar(80) not null unique,
    password_hash varchar(120) not null,
    role varchar(40) not null,
    ativo boolean not null default true,
    criado_em timestamp with time zone not null
);

create table pessoas (
    id uuid primary key,
    nome varchar(120) not null,
    cpf varchar(11) not null unique,
    email varchar(120) not null,
    data_nascimento date not null,
    status varchar(20) not null,
    criado_em timestamp with time zone not null,
    atualizado_em timestamp with time zone not null,
    constraint chk_pessoas_status check (status in ('ATIVO', 'INATIVO')),
    constraint chk_pessoas_cpf_digits check (cpf ~ '^[0-9]{11}$')
);

create table enderecos (
    id uuid primary key,
    pessoa_id uuid not null references pessoas(id) on delete cascade,
    cep varchar(8) not null,
    logradouro varchar(160) not null,
    numero varchar(20) not null,
    complemento varchar(80),
    bairro varchar(80) not null,
    cidade varchar(80) not null,
    uf varchar(2) not null,
    principal boolean not null default false,
    constraint chk_enderecos_cep_digits check (cep ~ '^[0-9]{8}$')
);

create unique index uq_enderecos_principal_por_pessoa
    on enderecos(pessoa_id)
    where principal = true;

create index idx_pessoas_nome on pessoas(lower(nome));
create index idx_pessoas_status on pessoas(status);
create index idx_enderecos_pessoa_id on enderecos(pessoa_id);
