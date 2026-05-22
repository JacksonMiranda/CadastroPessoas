import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { ToastService } from '../../shared/toast.service';
import { Pessoa, StatusPessoa } from './pessoa.models';
import { PessoaService } from './pessoa.service';

@Component({
  selector: 'app-pessoa-list',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './pessoa-list.component.html',
  styleUrl: './pessoa-list.component.css'
})
export class PessoaListComponent implements OnInit {
  private readonly pessoaService = inject(PessoaService);
  private readonly toastService = inject(ToastService);
  private readonly formBuilder = inject(FormBuilder);

  protected readonly pessoas = signal<Pessoa[]>([]);
  protected readonly loading = signal(true);
  protected readonly filterForm = this.formBuilder.nonNullable.group({
    q: [''],
    status: ['' as StatusPessoa | '']
  });

  ngOnInit(): void {
    this.carregar();
  }

  carregar(): void {
    this.loading.set(true);
    this.pessoaService
      .listar(this.filterForm.getRawValue())
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe((pessoas) => this.pessoas.set(pessoas));
  }

  limparFiltros(): void {
    this.filterForm.reset({ q: '', status: '' });
    this.carregar();
  }

  alterarStatus(pessoa: Pessoa): void {
    if (pessoa.status === 'ATIVO') {
      const motivo = window.prompt('Informe o motivo da inativacao:');
      if (!motivo?.trim()) {
        return;
      }
      this.pessoaService.alterarStatus(pessoa.id, { status: 'INATIVO', motivo }).subscribe(() => {
        this.toastService.show('Pessoa inativada com sucesso.', 'success');
        this.carregar();
      });
      return;
    }

    this.pessoaService.alterarStatus(pessoa.id, { status: 'ATIVO' }).subscribe(() => {
      this.toastService.show('Pessoa reativada com sucesso.', 'success');
      this.carregar();
    });
  }

  excluir(pessoa: Pessoa): void {
    if (!window.confirm(`Excluir ${pessoa.nome}?`)) {
      return;
    }
    this.pessoaService.excluir(pessoa.id).subscribe(() => {
      this.toastService.show('Pessoa excluida com sucesso.', 'success');
      this.carregar();
    });
  }
}
