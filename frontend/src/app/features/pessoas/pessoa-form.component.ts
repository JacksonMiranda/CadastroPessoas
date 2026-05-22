import { Component, OnInit, inject, signal } from '@angular/core';
import {
  ReactiveFormsModule,
  UntypedFormArray,
  UntypedFormBuilder,
  UntypedFormGroup,
  Validators
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { ToastService } from '../../shared/toast.service';
import { EnderecoRequest, PessoaCreateRequest, PessoaUpdateRequest } from './pessoa.models';
import { PessoaService } from './pessoa.service';
import { cepValidator, cpfValidator, onlyDigits, ufValidator } from './pessoa.validators';

@Component({
  selector: 'app-pessoa-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './pessoa-form.component.html',
  styleUrl: './pessoa-form.component.css'
})
export class PessoaFormComponent implements OnInit {
  private readonly formBuilder = inject(UntypedFormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly pessoaService = inject(PessoaService);
  private readonly toastService = inject(ToastService);

  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly pessoaId = signal<string | null>(null);
  protected readonly form = this.formBuilder.group({
    nome: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(120)]],
    cpf: ['', [Validators.required, cpfValidator()]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(120)]],
    dataNascimento: ['', [Validators.required]],
    enderecos: this.formBuilder.array([this.criarEnderecoForm(true)])
  });

  get enderecos(): UntypedFormArray {
    return this.form.get('enderecos') as UntypedFormArray;
  }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.pessoaId.set(id);
      this.form.get('cpf')?.disable();
      this.carregarPessoa(id);
    }
  }

  adicionarEndereco(): void {
    this.enderecos.push(this.criarEnderecoForm(false));
  }

  removerEndereco(index: number): void {
    if (this.enderecos.length === 1) {
      this.toastService.show('Mantenha pelo menos um endereco.', 'error');
      return;
    }
    this.enderecos.removeAt(index);
    if (!this.temPrincipal()) {
      this.marcarPrincipal(0);
    }
  }

  marcarPrincipal(index: number): void {
    this.enderecos.controls.forEach((control, currentIndex) => {
      control.get('principal')?.setValue(currentIndex === index);
    });
  }

  salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    if (!this.validarEnderecoPrincipal()) {
      return;
    }

    this.saving.set(true);
    const id = this.pessoaId();
    const request = this.montarRequest();
    const operation = id
      ? this.pessoaService.atualizar(id, request as PessoaUpdateRequest)
      : this.pessoaService.criar(request as PessoaCreateRequest);

    operation.pipe(finalize(() => this.saving.set(false))).subscribe((pessoa) => {
      this.toastService.show(id ? 'Pessoa atualizada com sucesso.' : 'Pessoa criada com sucesso.', 'success');
      void this.router.navigate(['/pessoas', pessoa.id]);
    });
  }

  isInvalid(field: string): boolean {
    const control = this.form.get(field);
    return Boolean(control?.touched && control.invalid);
  }

  isEnderecoInvalid(index: number, field: string): boolean {
    const control = this.enderecos.at(index).get(field);
    return Boolean(control?.touched && control.invalid);
  }

  private carregarPessoa(id: string): void {
    this.loading.set(true);
    this.pessoaService
      .buscarPorId(id)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe((pessoa) => {
        this.form.patchValue({
          nome: pessoa.nome,
          cpf: pessoa.cpf,
          email: pessoa.email,
          dataNascimento: pessoa.dataNascimento
        });
        this.enderecos.clear();
        pessoa.enderecos.forEach((endereco) => this.enderecos.push(this.criarEnderecoForm(endereco.principal, endereco)));
      });
  }

  private criarEnderecoForm(principal: boolean, endereco?: EnderecoRequest): UntypedFormGroup {
    return this.formBuilder.group({
      cep: [endereco?.cep ?? '', [Validators.required, cepValidator()]],
      logradouro: [endereco?.logradouro ?? '', [Validators.required, Validators.maxLength(160)]],
      numero: [endereco?.numero ?? '', [Validators.required, Validators.maxLength(20)]],
      complemento: [endereco?.complemento ?? '', [Validators.maxLength(80)]],
      bairro: [endereco?.bairro ?? '', [Validators.required, Validators.maxLength(80)]],
      cidade: [endereco?.cidade ?? '', [Validators.required, Validators.maxLength(80)]],
      uf: [endereco?.uf ?? '', [Validators.required, ufValidator()]],
      principal: [endereco?.principal ?? principal]
    });
  }

  private montarRequest(): PessoaCreateRequest | PessoaUpdateRequest {
    const rawValue = this.form.getRawValue();
    const enderecos = this.enderecos.getRawValue().map((endereco: EnderecoRequest) => ({
      cep: onlyDigits(endereco.cep),
      logradouro: endereco.logradouro.trim(),
      numero: endereco.numero.trim(),
      complemento: endereco.complemento?.trim() || null,
      bairro: endereco.bairro.trim(),
      cidade: endereco.cidade.trim(),
      uf: endereco.uf.toUpperCase(),
      principal: endereco.principal
    }));

    if (this.pessoaId()) {
      return {
        nome: rawValue.nome.trim(),
        email: rawValue.email.trim(),
        dataNascimento: rawValue.dataNascimento,
        enderecos
      };
    }

    return {
      nome: rawValue.nome.trim(),
      cpf: onlyDigits(rawValue.cpf),
      email: rawValue.email.trim(),
      dataNascimento: rawValue.dataNascimento,
      enderecos
    };
  }

  private validarEnderecoPrincipal(): boolean {
    const principais = this.enderecos.getRawValue().filter((endereco: EnderecoRequest) => endereco.principal).length;
    if (principais !== 1) {
      this.toastService.show('Informe exatamente um endereco principal.', 'error');
      return false;
    }
    return true;
  }

  private temPrincipal(): boolean {
    return this.enderecos.getRawValue().some((endereco: EnderecoRequest) => endereco.principal);
  }
}
