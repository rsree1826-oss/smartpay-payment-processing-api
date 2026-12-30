import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  provideHttpClientTesting,
} from '@angular/common/http/testing';

import { App } from './app';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('should render the title', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    expect(page.querySelector('h1')?.textContent).toContain('SmartPay');
  });

  it('shows an error when the idempotency key is empty', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    const form = page.querySelector('form') as HTMLFormElement;

    form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();

    expect(page.querySelector('[role="alert"]')?.textContent)
      .toContain('Enter an idempotency key of up to 255 characters.');
    TestBed.inject(HttpTestingController).expectNone(() => true);
  });
  it('rejects a non-positive amount', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    const key = page.querySelector('#idempotencyKey') as HTMLInputElement;
    const amount = page.querySelector('#amount') as HTMLInputElement;
    const form = page.querySelector('form') as HTMLFormElement;

    key.value = 'test-key';
    key.dispatchEvent(new Event('input', { bubbles: true }));
    amount.value = '0';
    amount.dispatchEvent(new Event('input', { bubbles: true }));
    await fixture.whenStable();

    form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();

    expect(page.querySelector('[role="alert"]')?.textContent).toBeTruthy();
    TestBed.inject(HttpTestingController).expectNone(() => true);
  });

  it('rejects an invalid currency code', async () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    await fixture.whenStable();

    const page = fixture.nativeElement as HTMLElement;
    const key = page.querySelector('#idempotencyKey') as HTMLInputElement;
    const amount = page.querySelector('#amount') as HTMLInputElement;
    const currency = page.querySelector('#currency') as HTMLInputElement;
    const form = page.querySelector('form') as HTMLFormElement;

    key.value = 'test-key';
    key.dispatchEvent(new Event('input', { bubbles: true }));
    amount.value = '25';
    amount.dispatchEvent(new Event('input', { bubbles: true }));
    currency.value = 'US';
    currency.dispatchEvent(new Event('input', { bubbles: true }));
    await fixture.whenStable();

    form.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    fixture.detectChanges();

    expect(page.querySelector('[role="alert"]')?.textContent)
      .toContain('Enter a three-letter currency code, such as USD.');
    TestBed.inject(HttpTestingController).expectNone(() => true);
  });

});
