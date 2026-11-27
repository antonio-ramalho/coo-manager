import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { positiveNumberValidator } from '../../../shared/validators/numbers/positive-number.validator';
import { futureDateValidator } from '../../../shared/validators/dates/future-date.validator';

export function buildBatchForm(fb: FormBuilder, isStandalone: boolean = false): FormGroup {
  return fb.group({
    inputProductId: [null, isStandalone ? [Validators.required] : []],
    batchCode: ['', [Validators.required, Validators.maxLength(50)]],
    quantityValue: ['', [Validators.required, positiveNumberValidator]],
    expirationDate: ['', [Validators.required, futureDateValidator]],
  });
}
