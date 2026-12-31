import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import type { Observable } from 'rxjs';

import type { Payment, PaymentRequest } from './payment.model';

@Injectable({ providedIn: 'root' })
export class PaymentApiService {
  private readonly http = inject(HttpClient);

  createPayment(request: PaymentRequest): Observable<Payment> {
    return this.http.post<Payment>('/api/payments', request);
  }

  getPayment(id: number): Observable<Payment> {
    return this.http.get<Payment>(`/api/payments/${id}`);
  }
  getRecentPayments(): Observable<Payment[]> {
    return this.http.get<Payment[]>('/api/payments');
  }
  explainPayment(id: number): Observable<{ explanation: string }> {
    return this.http.get<{ explanation: string }>(
      `/api/payments/${id}/explanation`
    );
  }
}
