import { Injectable, signal } from '@angular/core';

export type ToastType = 'success' | 'error' | 'info';

export interface ToastMessage {
  text: string;
  type: ToastType;
}

@Injectable({ providedIn: 'root' })
export class ToastService {
  readonly message = signal<ToastMessage | null>(null);

  show(text: string, type: ToastType = 'info'): void {
    this.message.set({ text, type });
    window.setTimeout(() => this.message.set(null), 4200);
  }
}
