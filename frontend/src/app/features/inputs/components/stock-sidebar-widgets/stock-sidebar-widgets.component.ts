import { Component, EventEmitter, inject, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { ExpiredBatch, ExpiringBatch } from '../../models/inventory-dashboard.model';
import { AlertCardComponent } from '../../../../shared/components/feedback/alert-card/alert-card.component';
import { AlertCardItem } from '../../../../shared/components/feedback/alert-card/alert-card.model';

/**
 * Dumb Component que orquestra os 2 cards laterais de monitoramento de lotes
 * através do AlertCardComponent genérico:
 * 1. Lotes a Vencer (upcoming)
 * 2. Lotes Vencidos (overdue)
 */
@Component({
  selector: 'app-stock-sidebar-widgets',
  standalone: true,
  imports: [CommonModule, TranslocoPipe, AlertCardComponent],
  templateUrl: './stock-sidebar-widgets.component.html',
  styleUrls: ['./stock-sidebar-widgets.component.scss'],
})
export class StockSidebarWidgetsComponent {
  private readonly transloco = inject(TranslocoService);

  @Input() expiringBatches: ExpiringBatch[] = [];
  @Input() expiredBatches: ExpiredBatch[] = [];
  @Input() loadingExpiring = false;
  @Input() loadingExpired = false;

  @Output() selectBatch = new EventEmitter<number>();

  get expiringItems(): AlertCardItem[] {
    if (!this.expiringBatches) return [];
    return this.expiringBatches.map((item) => {
      let tag = '';
      if (item.daysRemaining === 0) {
        tag = this.transloco.translate('inputs.widgets.dueToday');
      } else if (item.daysRemaining === 1) {
        tag = this.transloco.translate('inputs.widgets.dueTomorrow');
      } else {
        tag = this.transloco.translate('inputs.widgets.dueInDays', { days: item.daysRemaining });
      }

      return {
        id: item.batchId,
        primaryText: item.productName,
        tagText: tag,
        tagVariant: 'upcoming',
        valueText: `${item.currentQuantity} un`,
      };
    });
  }

  get expiredItems(): AlertCardItem[] {
    if (!this.expiredBatches) return [];
    return this.expiredBatches.map((item) => {
      const tag = this.transloco.translate('inputs.widgets.expiredDaysAgo', { days: item.daysExpired });

      return {
        id: item.batchId,
        primaryText: item.productName,
        tagText: tag,
        tagVariant: 'overdue',
        valueText: `${item.currentQuantity} un`,
        isAlertValue: true,
      };
    });
  }
}
