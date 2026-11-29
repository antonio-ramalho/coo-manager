import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { TranslocoPipe } from '@jsverse/transloco';
import {
  LucideCheckCircle2,
  LucideCreditCard,
  LucidePackage,
  LucideUser,
} from '@lucide/angular';
import { ButtonComponent } from '../../../../shared/components/ui/button/button-component';
import { BaseModalComponent } from '../../../../shared/components/feedback/base-modal/base-modal.component';
import { MeasureUnitAbbrPipe } from '../../../../shared/pipes/products/measure-unit-abbr.pipe';

export interface SaleConfirmationItem {
  productName: string;
  batchCode: string;
  quantity: number;
  measureUnit: string;
  unitPrice: number;
  totalPrice: number;
}

/**
 * Dumb Component que renderiza a caixa de diálogo modal de confirmação
 * de venda de insumos antes de enviar a requisição de finalização ao backend.
 */
@Component({
  selector: 'app-sale-confirmation-dialog',
  standalone: true,
  imports: [
    CommonModule,
    CurrencyPipe,
    TranslocoPipe,
    ButtonComponent,
    BaseModalComponent,
    MeasureUnitAbbrPipe,
    LucideCheckCircle2,
    LucideCreditCard,
    LucidePackage,
    LucideUser,
  ],
  templateUrl: './sale-confirmation-dialog.component.html',
  styleUrls: ['./sale-confirmation-dialog.component.scss'],
})
export class SaleConfirmationDialogComponent {
  @Input() isOpen = false;
  @Input() clientName = '';
  @Input() clientDocument = '';
  @Input() paymentCondition = '';
  @Input() paymentMethod = '';
  @Input() items: SaleConfirmationItem[] = [];
  @Input() totalValue = 0;
  @Input() isSubmitting = false;

  @Output() confirm = new EventEmitter<void>();
  @Output() cancel = new EventEmitter<void>();

  onConfirm(): void {
    if (!this.isSubmitting) {
      this.confirm.emit();
    }
  }

  onCancel(): void {
    this.cancel.emit();
  }
}
