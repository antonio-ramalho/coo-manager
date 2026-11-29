import { Component, Input } from '@angular/core';
import { CommonModule, DecimalPipe } from '@angular/common';
import { TranslocoPipe } from '@jsverse/transloco';
import {
  LucideRefreshCw,
  LucideCalendar,
  LucideTrendingUp,
  LucideCoins,
  LucideAlertOctagon,
} from '@lucide/angular';
import { KpiCardComponent } from '../../../../shared/components/feedback/kpi-card/kpi-card.component';

/**
 * Dumb Component de agrupamento para exibição dos 5 indicadores analíticos de estoque (BI):
 * - Giro de Estoque
 * - Cobertura de Estoque (Dias)
 * - Margem Bruta (%)
 * - GMROI (Retorno s/ Investimento em Estoque)
 * - Taxa de Perdas e Avarias (%)
 */
@Component({
  selector: 'app-stock-bi-kpi-cards',
  standalone: true,
  imports: [
    CommonModule,
    DecimalPipe,
    TranslocoPipe,
    KpiCardComponent,
    LucideRefreshCw,
    LucideCalendar,
    LucideTrendingUp,
    LucideCoins,
    LucideAlertOctagon,
  ],
  templateUrl: './stock-bi-kpi-cards.component.html',
  styleUrls: ['./stock-bi-kpi-cards.component.scss'],
})
export class StockBiKpiCardsComponent {
  @Input() turnoverRate = 0;
  @Input() coverageDays = 0;
  @Input() grossMargin = 0;
  @Input() gmroi = 0;
  @Input() lossRate = 0;
  @Input() loading = false;
}
