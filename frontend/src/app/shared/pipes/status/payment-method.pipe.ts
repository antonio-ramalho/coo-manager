import { Pipe, PipeTransform } from '@angular/core';
import { PaymentMethod, PAYMENT_METHOD_LABELS } from '../../enums/payment-method.enum';

@Pipe({
  name: 'paymentMethod',
  standalone: true,
})
export class PaymentMethodPipe implements PipeTransform {
  transform(value: PaymentMethod | string | null | undefined): string {
    if (!value) return 'Não informado';
    const normalized = value.toUpperCase() as PaymentMethod;
    return PAYMENT_METHOD_LABELS[normalized] || value;
  }
}
