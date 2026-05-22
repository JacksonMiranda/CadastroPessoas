import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { PessoaFormComponent } from './pessoa-form.component';
import { PessoaService } from './pessoa.service';

describe('PessoaFormComponent', () => {
  let pessoaService: jasmine.SpyObj<PessoaService>;

  beforeEach(async () => {
    pessoaService = jasmine.createSpyObj<PessoaService>('PessoaService', ['buscarPorId', 'criar', 'atualizar']);
    pessoaService.buscarPorId.and.returnValue(of(pessoaResponse()));
    pessoaService.criar.and.returnValue(of(pessoaResponse()));
    pessoaService.atualizar.and.returnValue(of(pessoaResponse()));

    await TestBed.configureTestingModule({
      imports: [PessoaFormComponent],
      providers: [
        provideRouter([]),
        { provide: PessoaService, useValue: pessoaService },
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: { get: () => null } } } }
      ]
    }).compileComponents();
  });

  it('deve bloquear envio com CPF invalido', () => {
    const fixture = TestBed.createComponent(PessoaFormComponent);
    const component = fixture.componentInstance as any;

    component.form.patchValue({
      nome: 'Joao Silva',
      cpf: '11111111111',
      email: 'joao@example.com',
      dataNascimento: '1991-01-10'
    });
    component.enderecos.at(0).patchValue(enderecoRequest());

    component.salvar();

    expect(component.form.get('cpf')?.hasError('cpf')).toBeTrue();
    expect(pessoaService.criar).not.toHaveBeenCalled();
  });

  function pessoaResponse() {
    return {
      id: 'pessoa-1',
      nome: 'Joao Silva',
      cpf: '39053344705',
      email: 'joao@example.com',
      dataNascimento: '1991-01-10',
      status: 'ATIVO' as const,
      enderecos: [{ id: 'endereco-1', ...enderecoRequest() }],
      criadoEm: '2026-05-21T10:00:00Z',
      atualizadoEm: '2026-05-21T10:00:00Z'
    };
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
