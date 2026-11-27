import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { positiveNumberValidator } from '../../../shared/validators/numbers/positive-number.validator';
import { ncmValidator } from '../../../shared/validators/documents/ncm.validator';

export function buildProductForm(fb: FormBuilder): FormGroup {
  return fb.group({
    productName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
    productCode: ['', [Validators.required, Validators.maxLength(50)]],
    measureUnit: ['', [Validators.required]],
    price: ['', [Validators.required, positiveNumberValidator]],
    ncm: ['', [Validators.required, ncmValidator]],
  });
}
