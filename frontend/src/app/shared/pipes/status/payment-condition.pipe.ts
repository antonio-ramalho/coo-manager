import { Pipe, PipeTransform } from '@angular/core';
import { PaymentCondition, PAYMENT_CONDITION_LABELS } from '../../enums/payment-condition.enum';

@Pipe({
  name: 'paymentCondition',
  standalone: true,
})
export class PaymentConditionPipe implements PipeTransform {
  transform(value: PaymentCondition | string | null | undefined): string {
    if (!value) return 'Não informado';
    const normalized = value.toUpperCase() as PaymentCondition;
    return PAYMENT_CONDITION_LABELS[normalized] || value;
  }
}
