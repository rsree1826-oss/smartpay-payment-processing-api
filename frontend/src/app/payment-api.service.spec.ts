import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';

import { PaymentApiService } from './payment-api.service';
import type { Payment, PaymentRequest } from './payment.model';

describe('PaymentApiService', () => {
  let service: PaymentApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });

    service = TestBed.inject(PaymentApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
  });

  it('sends a payment creation request', async () => {
    const request: PaymentRequest = {
      idempotencyKey: 'test-key',
      amount: 10,
      currency: 'USD'
    };

    const payment: Payment = {
      ...request,
      id: 1,
      status: 'SUCCESS'
    };

    const result = firstValueFrom(service.createPayment(request));
    const call = http.expectOne('/api/payments');

    expect(call.request.method).toBe('POST');
    expect(call.request.body).toEqual(request);

    call.flush(payment);

    expect(await result).toEqual(payment);
  });

  it('retrieves a payment by ID', async () => {
    const payment: Payment = {
      id: 1,
      idempotencyKey: 'test-key',
      amount: 10,
      currency: 'USD',
      status: 'SUCCESS'
    };

    const result = firstValueFrom(service.getPayment(1));
    const call = http.expectOne('/api/payments/1');

    expect(call.request.method).toBe('GET');

    call.flush(payment);

    expect(await result).toEqual(payment);
  });
  it('requests a payment explanation', async () => {
    const result = firstValueFrom(service.explainPayment(1));

    const request = http.expectOne('/api/payments/1/explanation');
    expect(request.request.method).toBe('GET');
    request.flush({ explanation: 'The simulated payment succeeded.' });

    expect(await result).toEqual({
      explanation: 'The simulated payment succeeded.'
    });
  });
});
