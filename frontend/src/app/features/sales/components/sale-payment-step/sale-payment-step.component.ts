import { Component, Input, computed } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { FormGroup, ReactiveFormsModule } from '@angular/forms';
import { TranslocoPipe } from '@jsverse/transloco';
import {
  LucideAlertCircle,
  LucideBanknote,
  LucideCalendarClock,
  LucideCreditCard,
  LucideLayers,
} from '@lucide/angular';
import { DateInputComponent } from '../../../../shared/components/forms/date-input/date-input.component';
import { PaymentMethod, PAYMENT_METHOD_LABELS } from '../../../../shared/enums/payment-method.enum';
import { PaymentCondition, PAYMENT_CONDITION_LABELS } from '../../../../shared/enums/payment-condition.enum';
import { SalesForm } from '../../forms/sales-form.builder';

export interface SimulatedInstallment {
  number: number;
  dueDate: Date;
  value: number;
}

@Component({
  selector: 'app-sale-payment-step',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    CurrencyPipe,
    DatePipe,
    TranslocoPipe,
    LucideCreditCard,
    LucideLayers,
    LucideBanknote,
    LucideCalendarClock,
    LucideAlertCircle,
    DateInputComponent,
  ],
  templateUrl: './sale-payment-step.component.html',
  styleUrls: ['./sale-payment-step.component.scss'],
})
export class SalePaymentStepComponent {
  @Input({ required: true }) formGroup!: FormGroup<SalesForm>;
  @Input() totalSaleValue = 0;

  readonly today = new Date();
  readonly PaymentMethod = PaymentMethod;
  readonly PaymentCondition = PaymentCondition;

  readonly paymentMethodsList = [
    { value: PaymentMethod.CASH, label: PAYMENT_METHOD_LABELS[PaymentMethod.CASH] },
    { value: PaymentMethod.PIX, label: PAYMENT_METHOD_LABELS[PaymentMethod.PIX] },
    { value: PaymentMethod.BANK_SLIP, label: PAYMENT_METHOD_LABELS[PaymentMethod.BANK_SLIP] },
    { value: PaymentMethod.CREDIT_CARD, label: PAYMENT_METHOD_LABELS[PaymentMethod.CREDIT_CARD] },
    { value: PaymentMethod.DEBIT_CARD, label: PAYMENT_METHOD_LABELS[PaymentMethod.DEBIT_CARD] },
    { value: PaymentMethod.BARTER, label: PAYMENT_METHOD_LABELS[PaymentMethod.BARTER] },
  ];

  readonly paymentConditionsList = [
    { value: PaymentCondition.IN_CASH, label: PAYMENT_CONDITION_LABELS[PaymentCondition.IN_CASH] },
    { value: PaymentCondition.INSTALLMENT, label: PAYMENT_CONDITION_LABELS[PaymentCondition.INSTALLMENT] },
  ];

  get isInstallment(): boolean {
    return this.formGroup.controls.paymentCondition.value === PaymentCondition.INSTALLMENT;
  }

  get canBePaidImmediately(): boolean {
    const method = this.formGroup.controls.paymentMethod.value;
    return (
      this.formGroup.controls.paymentCondition.value === PaymentCondition.IN_CASH &&
      (method === PaymentMethod.CASH || method === PaymentMethod.PIX || method === PaymentMethod.DEBIT_CARD)
    );
  }

  get simulatedInstallments(): SimulatedInstallment[] {
    if (!this.isInstallment || this.totalSaleValue <= 0) {
      return [];
    }

    const count = Math.max(1, Math.min(12, this.formGroup.controls.installmentCount.value || 1));
    const intervalDays = this.formGroup.controls.intervalDays.value || 30;
    const firstDueDateStr = this.formGroup.controls.firstDueDate.value;

    const baseDate = firstDueDateStr ? new Date(firstDueDateStr + 'T12:00:00') : new Date();

    const baseValue = Math.floor((this.totalSaleValue / count) * 100) / 100;
    const remainder = Math.round((this.totalSaleValue - baseValue * count) * 100) / 100;

    const list: SimulatedInstallment[] = [];
    for (let i = 1; i <= count; i++) {
      const dueDate = new Date(baseDate);
      if (i > 1) {
        dueDate.setDate(dueDate.getDate() + (i - 1) * intervalDays);
      }
      const val = i === 1 ? baseValue + remainder : baseValue;
      list.push({ number: i, dueDate, value: val });
    }

    return list;
  }
}
