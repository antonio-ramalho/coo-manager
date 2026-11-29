import { Pipe, PipeTransform } from '@angular/core';
import { InstallmentStatus, INSTALLMENT_STATUS_LABELS } from '../../enums/installment-status.enum';

@Pipe({
  name: 'installmentStatus',
  standalone: true,
})
export class InstallmentStatusPipe implements PipeTransform {
  transform(value: InstallmentStatus | string | null | undefined): string {
    if (!value) return 'Não informado';
    const normalized = value.toUpperCase() as InstallmentStatus;
    return INSTALLMENT_STATUS_LABELS[normalized] || value;
  }
}
