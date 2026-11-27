import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'receiptCode',
  standalone: true,
})
export class ReceiptCodePipe implements PipeTransform {
  transform(uuid: string | null | undefined): string {
    if (!uuid || !uuid.trim()) {
      return '—';
    }
    return uuid.trim().replace(/-/g, '').substring(0, 8).toUpperCase();
  }
}
