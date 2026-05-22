import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { ToastService } from '../../shared/toast.service';

export const errorInterceptor: HttpInterceptorFn = (request, next) => {
  const toastService = inject(ToastService);
  const authService = inject(AuthService);

  return next(request).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 || error.status === 403) {
        toastService.show('Sessao expirada ou acesso nao autorizado.', 'error');
        authService.logout();
      } else if (error.error?.message) {
        toastService.show(error.error.message, 'error');
      } else {
        toastService.show('Nao foi possivel concluir a operacao.', 'error');
      }
      return throwError(() => error);
    })
  );
};
