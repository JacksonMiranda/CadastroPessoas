import { Component, inject } from '@angular/core';
import { ToastService } from './toast.service';

@Component({
  selector: 'app-toast',
  template: `
    @if (toastService.message(); as message) {
      <div class="toast" [class.error]="message.type === 'error'" [class.success]="message.type === 'success'">
        {{ message.text }}
      </div>
    }
  `,
  styles: [`
    .toast {
      background: #172033;
      border-radius: 8px;
      bottom: 22px;
      box-shadow: 0 14px 34px rgba(23, 32, 51, 0.22);
      color: #ffffff;
      font-weight: 700;
      max-width: min(420px, calc(100vw - 32px));
      padding: 14px 16px;
      position: fixed;
      right: 22px;
      z-index: 50;
    }

    .toast.success {
      background: #0f6b3d;
    }

    .toast.error {
      background: #b42318;
    }
  `]
})
export class ToastComponent {
  protected readonly toastService = inject(ToastService);
}
