import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { InstallmentAlertsDto } from '../../models/sales-transaction.model';
import { AlertCardComponent } from '../../../../shared/components/feedback/alert-card/alert-card.component';
import { AlertCardItem } from '../../../../shared/components/feedback/alert-card/alert-card.model';

@Component({
  selector: 'app-sales-alerts-widget',
  standalone: true,
  imports: [CommonModule, TranslocoPipe, AlertCardComponent],
  templateUrl: './sales-alerts-widget.component.html',
  styleUrls: ['./sales-alerts-widget.component.scss'],
})
export class SalesAlertsWidgetComponent {
  private readonly transloco = inject(TranslocoService);
  private readonly currencyPipe = new CurrencyPipe('pt-BR');

  @Input() alerts: InstallmentAlertsDto | null = null;
  @Input() loading = false;

  @Output() viewSale = new EventEmitter<number>();
  @Output() openInstallments = new EventEmitter<number>();

  get upcomingItems(): AlertCardItem[] {
    if (!this.alerts?.upcomingInstallments) return [];
    return this.alerts.upcomingInstallments.map((item) => {
      let tag = '';
      if (item.daysDifference === 0) {
        tag = this.transloco.translate('sales.alerts.dueToday');
      } else if (item.daysDifference === 1) {
        tag = this.transloco.translate('sales.alerts.dueTomorrow');
      } else {
        tag = this.transloco.translate('sales.alerts.dueInDays', { days: item.daysDifference });
      }

      return {
        id: item.purchaseId,
        primaryText: item.clientName,
        tagText: tag,
        tagVariant: 'upcoming',
        valueText: this.currencyPipe.transform(item.value, 'BRL', 'symbol', '1.2-2') ?? `R$ ${item.value}`,
      };
    });
  }

  get overdueItems(): AlertCardItem[] {
    if (!this.alerts?.overdueInstallments) return [];
    return this.alerts.overdueInstallments.map((item) => {
      const tag = item.daysDifference === 1
        ? this.transloco.translate('sales.alerts.overdueOneDay')
        : this.transloco.translate('sales.alerts.overdueDays', { days: item.daysDifference });

      return {
        id: item.purchaseId,
        primaryText: item.clientName,
        tagText: tag,
        tagVariant: 'overdue',
        valueText: this.currencyPipe.transform(item.value, 'BRL', 'symbol', '1.2-2') ?? `R$ ${item.value}`,
        isAlertValue: true,
      };
    });
  }

  get upcomingTotalFormatted(): string {
    const val = this.alerts?.upcomingTotalValue ?? 0;
    return this.currencyPipe.transform(val, 'BRL', 'symbol', '1.2-2') ?? `R$ ${val}`;
  }

  get overdueTotalFormatted(): string {
    const val = this.alerts?.overdueTotalValue ?? 0;
    return this.currencyPipe.transform(val, 'BRL', 'symbol', '1.2-2') ?? `R$ ${val}`;
  }
}
