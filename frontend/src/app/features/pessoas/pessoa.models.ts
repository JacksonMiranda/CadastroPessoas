export type StatusPessoa = 'ATIVO' | 'INATIVO';

export interface EnderecoRequest {
  cep: string;
  logradouro: string;
  numero: string;
  complemento?: string | null;
  bairro: string;
  cidade: string;
  uf: string;
  principal: boolean;
}

export interface Endereco extends EnderecoRequest {
  id: string;
}

export interface Pessoa {
  id: string;
  nome: string;
  cpf: string;
  email: string;
  dataNascimento: string;
  status: StatusPessoa;
  enderecos: Endereco[];
  criadoEm: string;
  atualizadoEm: string;
}

export interface PessoaCreateRequest {
  nome: string;
  cpf: string;
  email: string;
  dataNascimento: string;
  enderecos: EnderecoRequest[];
}

export interface PessoaUpdateRequest {
  nome: string;
  email: string;
  dataNascimento: string;
  enderecos: EnderecoRequest[];
}

export interface StatusUpdateRequest {
  status: StatusPessoa;
  motivo?: string;
}
