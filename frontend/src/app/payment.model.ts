export interface PaymentRequest {
  idempotencyKey: string;
  amount: number;
  currency: string;
}

export interface Payment {
  id: number;
  idempotencyKey: string;
  amount: number;
  currency: string;
  status: string;
}
