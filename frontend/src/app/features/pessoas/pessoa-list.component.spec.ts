import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { PessoaListComponent } from './pessoa-list.component';
import { Pessoa } from './pessoa.models';
import { PessoaService } from './pessoa.service';

describe('PessoaListComponent', () => {
  let pessoaService: jasmine.SpyObj<PessoaService>;

  beforeEach(async () => {
    pessoaService = jasmine.createSpyObj<PessoaService>('PessoaService', ['listar', 'alterarStatus', 'excluir']);

    await TestBed.configureTestingModule({
      imports: [PessoaListComponent],
      providers: [provideRouter([]), { provide: PessoaService, useValue: pessoaService }]
    }).compileComponents();
  });

  it('deve renderizar pessoas retornadas pela API', () => {
    pessoaService.listar.and.returnValue(of([pessoaResponse()]));

    const fixture = TestBed.createComponent(PessoaListComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Joao Silva');
    expect(compiled.textContent).toContain('39053344705');
  });

  it('deve exibir empty state quando nao houver registros', () => {
    pessoaService.listar.and.returnValue(of([]));

    const fixture = TestBed.createComponent(PessoaListComponent);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.textContent).toContain('Nenhuma pessoa encontrada.');
  });

  function pessoaResponse(): Pessoa {
    return {
      id: 'pessoa-1',
      nome: 'Joao Silva',
      cpf: '39053344705',
      email: 'joao@example.com',
      dataNascimento: '1991-01-10',
      status: 'ATIVO',
      enderecos: [
        {
          id: 'endereco-1',
          cep: '01001000',
          logradouro: 'Praca da Se',
          numero: '100',
          complemento: null,
          bairro: 'Se',
          cidade: 'Sao Paulo',
          uf: 'SP',
          principal: true
        }
      ],
      criadoEm: '2026-05-21T10:00:00Z',
      atualizadoEm: '2026-05-21T10:00:00Z'
    };
  }
});
