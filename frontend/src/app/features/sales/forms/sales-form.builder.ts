import { FormArray, FormBuilder, FormControl, FormGroup, Validators } from '@angular/forms';
import { MeasureUnit } from '../../../shared/enums/measure-unit';
import { PaymentCondition } from '../../../shared/enums/payment-condition.enum';
import { PaymentMethod } from '../../../shared/enums/payment-method.enum';
import { SaleCartItem } from '../models/sales-transaction.model';

export interface SalesItemForm {
  batchId: FormControl<number | null>;
  productName: FormControl<string>;
  batchCode: FormControl<string>;
  quantity: FormControl<number | null>;
  availableStock: FormControl<number>;
  unitPrice: FormControl<number>;
  measureUnit: FormControl<string>;
  totalPrice: FormControl<number>;
}

export interface SalesForm {
  personId: FormControl<number | null>;
  items: FormArray<FormGroup<SalesItemForm>>;
  paymentCondition: FormControl<PaymentCondition>;
  paymentMethod: FormControl<PaymentMethod>;
  installmentCount: FormControl<number>;
  firstDueDate: FormControl<string | null>;
  intervalDays: FormControl<number>;
  immediatePayment: FormControl<boolean>;
}

/**
 * Cria o formulário reativo para um item de venda (lote selecionado).
 */
export function buildSalesItemForm(
  fb: FormBuilder,
  item?: Partial<SaleCartItem>,
): FormGroup<SalesItemForm> {
  const quantity = item?.quantity ?? 1;
  const unitPrice = item?.unitPrice ?? 0;
  const availableStock = item?.availableStock ?? 0;

  return fb.group<SalesItemForm>({
    batchId: fb.control<number | null>(item?.batchId ?? null, [Validators.required]),
    productName: fb.control<string>(item?.productName ?? '', { nonNullable: true }),
    batchCode: fb.control<string>(item?.batchCode ?? '', { nonNullable: true }),
    quantity: fb.control<number | null>(quantity, [
      Validators.required,
      Validators.min(0.001),
      Validators.max(availableStock > 0 ? availableStock : 999999),
    ]),
    availableStock: fb.control<number>(availableStock, { nonNullable: true }),
    unitPrice: fb.control<number>(unitPrice, { nonNullable: true }),
    measureUnit: fb.control<string>(item?.measureUnit ?? MeasureUnit.UNIT, { nonNullable: true }),
    totalPrice: fb.control<number>(quantity * unitPrice, { nonNullable: true }),
  });
}

/**
 * Factory function isolada para a construção do formulário principal de Venda/Saída.
 */
export function buildSalesForm(fb: FormBuilder): FormGroup<SalesForm> {
  const defaultDueDate = new Date();
  defaultDueDate.setDate(defaultDueDate.getDate() + 30);
  const formattedDueDate = defaultDueDate.toISOString().split('T')[0];

  return fb.group<SalesForm>({
    personId: fb.control<number | null>(null, [Validators.required]),
    items: fb.array<FormGroup<SalesItemForm>>([], [Validators.required, Validators.minLength(1)]),
    paymentCondition: fb.control<PaymentCondition>(PaymentCondition.IN_CASH, { nonNullable: true }),
    paymentMethod: fb.control<PaymentMethod>(PaymentMethod.CASH, { nonNullable: true }),
    installmentCount: fb.control<number>(1, { nonNullable: true, validators: [Validators.required, Validators.min(1), Validators.max(12)] }),
    firstDueDate: fb.control<string | null>(formattedDueDate),
    intervalDays: fb.control<number>(30, { nonNullable: true, validators: [Validators.required, Validators.min(1)] }),
    immediatePayment: fb.control<boolean>(false, { nonNullable: true }),
  });
}
