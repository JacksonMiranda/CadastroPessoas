import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { environment } from '../../../environments/environment';
import { PessoaService } from './pessoa.service';

describe('PessoaService', () => {
  let service: PessoaService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(PessoaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deve listar pessoas com filtros', () => {
    service.listar({ status: 'ATIVO', q: 'joao' }).subscribe((response) => {
      expect(response.length).toBe(1);
      expect(response[0].nome).toBe('Joao Silva');
    });

    const request = httpMock.expectOne((req) => req.url === `${environment.apiUrl}/pessoas`);
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('status')).toBe('ATIVO');
    expect(request.request.params.get('q')).toBe('joao');
    request.flush([pessoaResponse()]);
  });

  it('deve criar pessoa', () => {
    const payload = {
      nome: 'Joao Silva',
      cpf: '39053344705',
      email: 'joao@example.com',
      dataNascimento: '1991-01-10',
      enderecos: [enderecoRequest()]
    };

    service.criar(payload).subscribe((response) => expect(response.id).toBe('pessoa-1'));

    const request = httpMock.expectOne(`${environment.apiUrl}/pessoas`);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(payload);
    request.flush(pessoaResponse());
  });

  it('deve alterar status', () => {
    service.alterarStatus('pessoa-1', { status: 'INATIVO', motivo: 'Teste' }).subscribe((response) => {
      expect(response.status).toBe('INATIVO');
    });

    const request = httpMock.expectOne(`${environment.apiUrl}/pessoas/pessoa-1/status`);
    expect(request.request.method).toBe('PATCH');
    request.flush({ ...pessoaResponse(), status: 'INATIVO' });
  });

  function pessoaResponse() {
    return {
      id: 'pessoa-1',
      nome: 'Joao Silva',
      cpf: '39053344705',
      email: 'joao@example.com',
      dataNascimento: '1991-01-10',
      status: 'ATIVO',
      enderecos: [{ id: 'endereco-1', ...enderecoRequest() }],
      criadoEm: '2026-05-21T10:00:00Z',
      atualizadoEm: '2026-05-21T10:00:00Z'
    } as const;
  }

  function enderecoRequest() {
    return {
      cep: '01001000',
      logradouro: 'Praca da Se',
      numero: '100',
      complemento: null,
      bairro: 'Se',
      cidade: 'Sao Paulo',
      uf: 'SP',
      principal: true
    };
  }
});
