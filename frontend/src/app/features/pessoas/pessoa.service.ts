import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { environment } from '../../../environments/environment';
import { Pessoa, PessoaCreateRequest, PessoaUpdateRequest, StatusPessoa, StatusUpdateRequest } from './pessoa.models';

@Injectable({ providedIn: 'root' })
export class PessoaService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/pessoas`;

  listar(filters: { status?: StatusPessoa | ''; q?: string } = {}) {
    let params = new HttpParams();
    if (filters.status) {
      params = params.set('status', filters.status);
    }
    if (filters.q?.trim()) {
      params = params.set('q', filters.q.trim());
    }
    return this.http.get<Pessoa[]>(this.baseUrl, { params });
  }

  buscarPorId(id: string) {
    return this.http.get<Pessoa>(`${this.baseUrl}/${id}`);
  }

  criar(request: PessoaCreateRequest) {
    return this.http.post<Pessoa>(this.baseUrl, request);
  }

  atualizar(id: string, request: PessoaUpdateRequest) {
    return this.http.put<Pessoa>(`${this.baseUrl}/${id}`, request);
  }

  alterarStatus(id: string, request: StatusUpdateRequest) {
    return this.http.patch<Pessoa>(`${this.baseUrl}/${id}/status`, request);
  }

  excluir(id: string) {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
