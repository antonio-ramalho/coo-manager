import { Component, Input } from '@angular/core';
import { CommonModule, DecimalPipe } from '@angular/common';
import { TranslocoPipe } from '@jsverse/transloco';
import {
  LucideUsers,
  LucideUserCheck,
  LucideRepeat,
  LucideUserX,
} from '@lucide/angular';
import { KpiCardComponent } from '../../../../shared/components/feedback/kpi-card/kpi-card.component';

/**
 * Dumb Component de agrupamento para exibição dos KPIs de CRM e Carteira de Clientes:
 * - Total de Clientes Ativos
 * - Taxa de Retenção (%)
 * - Taxa de Recompra (%)
 * - Clientes em Risco de Churn (> 60 dias)
 */
@Component({
  selector: 'app-client-kpi-cards',
  standalone: true,
  imports: [
    CommonModule,
    DecimalPipe,
    TranslocoPipe,
    KpiCardComponent,
    LucideUsers,
    LucideUserCheck,
    LucideRepeat,
    LucideUserX,
  ],
  templateUrl: './client-kpi-cards.component.html',
  styleUrls: ['./client-kpi-cards.component.scss'],
})
export class ClientKpiCardsComponent {
  @Input() activeClients = 0;
  @Input() retentionRate = 0;
  @Input() repurchaseRate = 0;
  @Input() churnRiskCount = 0;
  @Input() loading = false;
}
