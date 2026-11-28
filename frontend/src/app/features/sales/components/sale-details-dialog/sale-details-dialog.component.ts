import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { TranslocoPipe } from '@jsverse/transloco';
import {
  LucideCreditCard,
  LucideFileText,
  LucidePrinter,
  LucideReceiptText,
  LucideRotateCcw,
  LucideUser,
} from '@lucide/angular';
import { ButtonComponent } from '../../../../shared/components/ui/button/button-component';
import { LoadingSpinnerComponent } from '../../../../shared/components/ui/loading-spinner/loading-spinner.component';
import { BaseModalComponent } from '../../../../shared/components/feedback/base-modal/base-modal.component';
import { MeasureUnitAbbrPipe } from '../../../../shared/pipes/products/measure-unit-abbr.pipe';
import { ReceiptCodePipe } from '../../../../shared/pipes/documents/receipt-code.pipe';
import { CpfCnpjPipe } from '../../../../shared/pipes/documents/cpf-cnpj.pipe';
import { PaymentStatusPipe } from '../../../../shared/pipes/status/payment-status.pipe';
import { PaymentMethodPipe } from '../../../../shared/pipes/status/payment-method.pipe';
import { PaymentConditionPipe } from '../../../../shared/pipes/status/payment-condition.pipe';
import { InstallmentStatusPipe } from '../../../../shared/pipes/status/installment-status.pipe';
import { PaymentStatus, PAYMENT_STATUS_CLASSES } from '../../../../shared/enums/payment-status.enum';
import { InstallmentStatus, INSTALLMENT_STATUS_CLASSES } from '../../../../shared/enums/installment-status.enum';
import { Status } from '../../../../shared/enums/status';
import { SalesDto } from '../../models/sales-transaction.model';

@Component({
  selector: 'app-sale-details-dialog',
  standalone: true,
  imports: [
    CommonModule,
    CurrencyPipe,
    DatePipe,
    TranslocoPipe,
    ButtonComponent,
    LoadingSpinnerComponent,
    BaseModalComponent,
    MeasureUnitAbbrPipe,
    ReceiptCodePipe,
    CpfCnpjPipe,
    PaymentStatusPipe,
    PaymentMethodPipe,
    PaymentConditionPipe,
    InstallmentStatusPipe,
    LucideReceiptText,
    LucideUser,
    LucideFileText,
    LucideCreditCard,
    LucidePrinter,
    LucideRotateCcw,
  ],
  templateUrl: './sale-details-dialog.component.html',
  styleUrls: ['./sale-details-dialog.component.scss'],
})
export class SaleDetailsDialogComponent {
  @Input() isOpen = false;
  @Input() loading = false;
  @Input() sale: SalesDto | null = null;

  @Output() close = new EventEmitter<void>();
  @Output() printReceipt = new EventEmitter<number>();
  @Output() refundSale = new EventEmitter<number>();

  readonly Status = Status;
  readonly PaymentStatus = PaymentStatus;
  readonly InstallmentStatus = InstallmentStatus;

  getStatusBadgeClass(status: PaymentStatus | string): string {
    const normalized = (typeof status === 'string' ? status.toUpperCase() : status) as PaymentStatus;
    return PAYMENT_STATUS_CLASSES[normalized] || 'status-neutral';
  }

  getInstallmentBadgeClass(status: InstallmentStatus | string): string {
    const normalized = (typeof status === 'string' ? status.toUpperCase() : status) as InstallmentStatus;
    return INSTALLMENT_STATUS_CLASSES[normalized] || 'status-neutral';
  }

  onPrintReceipt(): void {
    if (this.sale) {
      this.printReceipt.emit(this.sale.id);
    }
  }

  onRefundSale(): void {
    if (this.sale) {
      this.refundSale.emit(this.sale.id);
    }
  }

  onClose(): void {
    this.close.emit();
  }
}
