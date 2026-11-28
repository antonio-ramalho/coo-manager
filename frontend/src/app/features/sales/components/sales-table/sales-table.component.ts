import { Component, EventEmitter, inject, Input, OnInit, Output, TemplateRef, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { SearchBarComponent } from '../../../../shared/components/lists/search-bar/search-bar-component';
import { PaginationComponent } from '../../../../shared/components/lists/generic-pagination/pagination-component';
import { GenericTableComponent } from '../../../../shared/components/tables/generic-table/generic-table.component';
import { TableColumn } from '../../../../shared/components/tables/generic-table/table-column.model';
import { ActionMenuComponent } from '../../../../shared/components/ui/action-menu/action-menu.component';
import { ActionMenuItem } from '../../../../shared/components/ui/action-menu/action-menu-item.model';
import { ReceiptCodePipe } from '../../../../shared/pipes/documents/receipt-code.pipe';
import { SalesTableItem } from '../../models/sales-transaction.model';
import { PaymentStatus } from '../../../../shared/enums/payment-status.enum';
import { PaymentCondition } from '../../../../shared/enums/payment-condition.enum';

/**
 * Dumb Component que empacota a visualização da tabela densa de vendas/saídas,
 * com busca multi-critério, paginação e menu de ações padronizado (ActionMenuComponent).
 */
@Component({
  selector: 'app-sales-table',
  standalone: true,
  imports: [
    CommonModule,
    TranslocoPipe,
    SearchBarComponent,
    PaginationComponent,
    GenericTableComponent,
    ActionMenuComponent,
  ],
  templateUrl: './sales-table.component.html',
  styleUrls: ['./sales-table.component.scss'],
})
export class SalesTableComponent implements OnInit {
  private readonly transloco = inject(TranslocoService);
  private readonly receiptCodePipe = new ReceiptCodePipe();

  @Input() sales: SalesTableItem[] = [];
  @Input() loading: boolean = false;
  @Input() currentPage: number = 1;
  @Input() totalElements: number = 0;

  @Output() searchChange = new EventEmitter<string>();
  @Output() pageChange = new EventEmitter<number>();
  @Output() filterClick = new EventEmitter<void>();
  @Output() viewDetails = new EventEmitter<number>();
  @Output() manageInstallments = new EventEmitter<number>();
  @Output() registerPayment = new EventEmitter<number>();
  @Output() cancelSale = new EventEmitter<number>();
  @Output() printReceipt = new EventEmitter<number>();
  @Output() refundSale = new EventEmitter<number>();

  @ViewChild('actionsTemplate', { static: true }) actionsTemplate!: TemplateRef<any>;

  columns: TableColumn<SalesTableItem>[] = [];

  ngOnInit(): void {
    this.columns = [
      { key: 'clientName', header: this.transloco.translate('sales.table.client'), field: 'clientName' },
      {
        key: 'uuid',
        header: this.transloco.translate('sales.table.code'),
        formatter: (row) => this.receiptCodePipe.transform(row.uuid),
      },
      { key: 'purchaseDate', header: this.transloco.translate('sales.table.date'), field: 'purchaseDate', type: 'date' },
      {
        key: 'payment',
        header: this.transloco.translate('sales.table.payment'),
        formatter: (row) => {
          const isInst = row.paymentCondition === 'INSTALLMENT';
          const cond = isInst ? `${row.installmentCount || 1}x` : 'À vista';
          const method = row.paymentMethodDescription || '';
          return method ? `${cond} (${method})` : cond;
        },
      },
      {
        key: 'totalValue',
        header: this.transloco.translate('sales.table.value'),
        field: 'totalValue',
        type: 'currency',
      },
      {
        key: 'status',
        header: this.transloco.translate('sales.table.status'),
        field: 'paymentStatusDescription',
        type: 'badge',
        cellClass: (row) => this.getStatusClass(row.paymentStatus),
      },
      {
        key: 'actions',
        header: '',
        width: '48px',
        align: 'center',
        cellTemplate: this.actionsTemplate,
      },
    ];
  }

  getRowActions(row: SalesTableItem): ActionMenuItem[] {
    const actions: ActionMenuItem[] = [
      {
        label: this.transloco.translate('sales.actions.viewDetails'),
        action: () => this.viewDetails.emit(row.id),
      },
    ];

    if (row.paymentCondition === PaymentCondition.INSTALLMENT) {
      actions.push({
        label: this.transloco.translate('sales.actions.installments'),
        action: () => this.manageInstallments.emit(row.id),
      });
    }

    actions.push({
      label: this.transloco.translate('sales.actions.printReceipt'),
      action: () => this.printReceipt.emit(row.id),
    });

    if (row.paymentStatus === PaymentStatus.PENDING) {
      actions.push({
        label: this.transloco.translate('sales.actions.fullPayment'),
        action: () => this.registerPayment.emit(row.id),
      });
    }

    if (row.paymentStatus === PaymentStatus.PAID || row.paymentStatus === PaymentStatus.PARTIALLY_PAID) {
      actions.push({
        label: this.transloco.translate('sales.actions.refundSale'),
        action: () => this.refundSale.emit(row.id),
      });
    }

    if (row.paymentStatus !== PaymentStatus.CANCELED && row.paymentStatus !== PaymentStatus.REFUNDED) {
      actions.push({
        label: this.transloco.translate('sales.actions.cancelSale'),
        danger: true,
        dividerAbove: true,
        action: () => this.cancelSale.emit(row.id),
      });
    }

    return actions;
  }

  private getStatusClass(status: PaymentStatus | string): string {
    switch (status) {
      case PaymentStatus.PAID:
        return 'badge-success';
      case PaymentStatus.PARTIALLY_PAID:
        return 'badge-warning';
      case PaymentStatus.PENDING:
        return 'badge-pending';
      case PaymentStatus.CANCELED:
      case PaymentStatus.COMPLETED:
        return 'badge-danger';
      case PaymentStatus.REFUNDED:
        return 'badge-neutral';
      default:
        return 'badge-neutral';
    }
  }
}
