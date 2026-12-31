import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterOutlet } from '@angular/router';

import { PaymentApiService } from './payment-api.service';
import type { Payment } from './payment.model';

@Component({
  selector: 'app-root',
  imports: [FormsModule, RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private readonly paymentApi = inject(PaymentApiService);

  protected idempotencyKey = '';
  protected amount = '';
  protected currency = 'USD';
  protected lookupId = '';

  protected readonly createdPayment = signal<Payment | null>(null);
  protected readonly foundPayment = signal<Payment | null>(null);
  protected readonly createError = signal('');
  protected readonly lookupError = signal('');
  protected readonly creating = signal(false);
  protected readonly lookingUp = signal(false);

  protected createPayment(): void {
    if (this.creating()) return;

    this.createError.set('');
    this.createdPayment.set(null);

    const key = this.idempotencyKey.trim();
    const amountText = this.amount.trim();
    const currency = this.currency.trim().toUpperCase();

    if (!key || key.length > 255) {
      this.createError.set('Enter an idempotency key of up to 255 characters.');
      return;
    }

    if (
      !/^\d{1,12}(\.\d{1,2})?$/.test(amountText) ||
      Number(amountText) < 0.01
    ) {
      this.createError.set(
        'Enter an amount from 0.01 to 999999999999.99, with up to two decimal places.'
      );
      return;
    }

    if (!/^[A-Z]{3}$/.test(currency)) {
      this.createError.set('Enter a three-letter currency code, such as USD.');
      return;
    }

    this.creating.set(true);

    this.paymentApi.createPayment({
      idempotencyKey: key,
      amount: Number(amountText),
      currency
    }).subscribe({
      next: payment => {
        this.createdPayment.set(payment);
        this.creating.set(false);
      },
      error: (error: unknown) => {
        this.createError.set(this.errorMessage(error));
        this.creating.set(false);
      }
    });
  }

  protected findPayment(): void {
    if (this.lookingUp()) return;

    this.lookupError.set('');
    this.foundPayment.set(null);

    const idText = this.lookupId.trim();
    const id = Number(idText);

    if (!/^\d+$/.test(idText) || !Number.isSafeInteger(id) || id < 1) {
      this.lookupError.set('Enter a valid positive payment ID.');
      return;
    }

    this.lookingUp.set(true);

    this.paymentApi.getPayment(id).subscribe({
      next: payment => {
        this.foundPayment.set(payment);
        this.lookingUp.set(false);
      },
      error: (error: unknown) => {
        this.lookupError.set(this.errorMessage(error));
        this.lookingUp.set(false);
      }
    });
  }

  private errorMessage(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      const body: unknown = error.error;

      if (
        typeof body === 'object' &&
        body !== null &&
        'message' in body &&
        typeof body.message === 'string'
      ) {
        return body.message;
      }

      if (error.status === 0) {
        return 'Unable to reach the backend. Check that both servers are running.';
      }

      return `Request failed with status ${error.status}.`;
    }

    return 'Something went wrong. Please try again.';
  }
  protected readonly recentPayments = signal<Payment[]>([]);
  protected readonly historyError = signal('');
  protected readonly historyLoading = signal(false);
  protected readonly historyLoaded = signal(false);

  protected loadRecentPayments(): void {
    this.historyError.set('');
    this.historyLoading.set(true);

    this.paymentApi.getRecentPayments().subscribe({
      next: (payments) => {
        this.recentPayments.set(payments);
        this.historyLoaded.set(true);
        this.historyLoading.set(false);
      },
      error: () => {
        this.historyError.set('Could not load payment history.');
        this.historyLoading.set(false);
      },
    });
  }
  protected readonly explanation = signal('');
  protected readonly explanationError = signal('');
  protected readonly explanationPaymentId = signal<number | null>(null);
  protected readonly explanationLoading = signal(false);

  protected explainPayment(id: number): void {
    this.explanationPaymentId.set(id);
    this.explanation.set('');
    this.explanationError.set('');
    this.explanationLoading.set(true);

    this.paymentApi.explainPayment(id).subscribe({
      next: (result) => {
        this.explanation.set(result.explanation);
        this.explanationLoading.set(false);
      },
      error: () => {
        this.explanationError.set(
          'Unable to generate an explanation. Check that Ollama is running.'
        );
        this.explanationLoading.set(false);
      }
    });
  }

}
