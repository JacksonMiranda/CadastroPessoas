import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { ToastService } from '../../shared/toast.service';
import { Pessoa } from './pessoa.models';
import { PessoaService } from './pessoa.service';

@Component({
  selector: 'app-pessoa-detail',
  imports: [RouterLink],
  templateUrl: './pessoa-detail.component.html',
  styleUrl: './pessoa-detail.component.css'
})
export class PessoaDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly pessoaService = inject(PessoaService);
  private readonly toastService = inject(ToastService);

  protected readonly loading = signal(true);
  protected readonly pessoa = signal<Pessoa | null>(null);

  ngOnInit(): void {
    this.carregar();
  }

  carregar(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      void this.router.navigate(['/pessoas']);
      return;
    }

    this.loading.set(true);
    this.pessoaService
      .buscarPorId(id)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe((pessoa) => this.pessoa.set(pessoa));
  }

  alterarStatus(): void {
    const pessoa = this.pessoa();
    if (!pessoa) {
      return;
    }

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

  excluir(): void {
    const pessoa = this.pessoa();
    if (!pessoa || !window.confirm(`Excluir ${pessoa.nome}?`)) {
      return;
    }

    this.pessoaService.excluir(pessoa.id).subscribe(() => {
      this.toastService.show('Pessoa excluida com sucesso.', 'success');
      void this.router.navigate(['/pessoas']);
    });
  }
}
