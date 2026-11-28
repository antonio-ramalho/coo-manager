import { Component, Input } from '@angular/core';
import { CommonModule, CurrencyPipe, DecimalPipe } from '@angular/common';
import { TranslocoPipe } from '@jsverse/transloco';
import {
  LucideDollarSign,
  LucideTrendingUp,
  LucideShoppingBag,
  LucideArrowUpRight,
  LucideArrowDownRight,
} from '@lucide/angular';
import { KpiCardComponent } from '../../../../shared/components/feedback/kpi-card/kpi-card.component';

/**
 * Dumb Component de agrupamento para os indicadores-chave de performance comerciais:
 * - Faturamento Real Consolidado (com comparativos MoM e YoY)
 * - Ticket Médio por Venda
 * - Itens por Pedido (Profundidade da Cesta)
 */
@Component({
  selector: 'app-sales-kpi-cards',
  standalone: true,
  imports: [
    CommonModule,
    CurrencyPipe,
    DecimalPipe,
    TranslocoPipe,
    KpiCardComponent,
    LucideDollarSign,
    LucideTrendingUp,
    LucideShoppingBag,
    LucideArrowUpRight,
    LucideArrowDownRight,
  ],
  templateUrl: './sales-kpi-cards.component.html',
  styleUrls: ['./sales-kpi-cards.component.scss'],
})
export class SalesKpiCardsComponent {
  @Input() totalRevenue: number = 0;
  @Input() growthMoM: number = 0;
  @Input() growthYoY: number = 0;
  @Input() averageTicket: number = 0;
  @Input() itemsPerOrder: number = 0;
  @Input() loading: boolean = false;
}
