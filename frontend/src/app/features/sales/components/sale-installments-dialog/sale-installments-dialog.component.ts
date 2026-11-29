import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { TranslocoPipe } from '@jsverse/transloco';
import {
  LucideCheck,
  LucideLayers,
  LucideReceiptText,
} from '@lucide/angular';
import { ButtonComponent } from '../../../../shared/components/ui/button/button-component';
import { LoadingSpinnerComponent } from '../../../../shared/components/ui/loading-spinner/loading-spinner.component';
import { BaseModalComponent } from '../../../../shared/components/feedback/base-modal/base-modal.component';
import { ReceiptCodePipe } from '../../../../shared/pipes/documents/receipt-code.pipe';
import { InstallmentStatusPipe } from '../../../../shared/pipes/status/installment-status.pipe';
import { InstallmentStatus, INSTALLMENT_STATUS_CLASSES } from '../../../../shared/enums/installment-status.enum';
import { PurchaseInstallmentItem, SalesDto } from '../../models/sales-transaction.model';

@Component({
  selector: 'app-sale-installments-dialog',
  standalone: true,
  imports: [
    CommonModule,
    CurrencyPipe,
    DatePipe,
    TranslocoPipe,
    ButtonComponent,
    LoadingSpinnerComponent,
    BaseModalComponent,
    ReceiptCodePipe,
    InstallmentStatusPipe,
    LucideLayers,
    LucideCheck,
  ],
  templateUrl: './sale-installments-dialog.component.html',
  styleUrls: ['./sale-installments-dialog.component.scss'],
})
export class SaleInstallmentsDialogComponent {
  @Input() isOpen = false;
  @Input() loading = false;
  @Input() sale: SalesDto | null = null;
  @Input() payingInstallmentId: number | null = null;

  @Output() close = new EventEmitter<void>();
  @Output() payInstallment = new EventEmitter<{ purchaseId: number; installmentId: number }>();

  readonly InstallmentStatus = InstallmentStatus;

  get installments(): PurchaseInstallmentItem[] {
    return this.sale?.installments ?? [];
  }

  get totalPaidValue(): number {
    return this.installments
      .filter((i) => i.status === InstallmentStatus.PAID)
      .reduce((acc, i) => acc + i.value, 0);
  }

  get totalPendingValue(): number {
    return this.installments
      .filter((i) => i.status === InstallmentStatus.PENDING || i.status === InstallmentStatus.OVERDUE)
      .reduce((acc, i) => acc + i.value, 0);
  }

  get paidCount(): number {
    return this.installments.filter((i) => i.status === InstallmentStatus.PAID).length;
  }

  getBadgeClass(status: InstallmentStatus | string): string {
    const normalized = (typeof status === 'string' ? status.toUpperCase() : status) as InstallmentStatus;
    return INSTALLMENT_STATUS_CLASSES[normalized] || 'status-neutral';
  }

  onPay(installmentId: number): void {
    if (this.sale) {
      this.payInstallment.emit({ purchaseId: this.sale.id, installmentId });
    }
  }

  onClose(): void {
    this.close.emit();
  }
}
