import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MetricTooltipComponent } from '../metric-tooltip/metric-tooltip.component';
import { KpiIconVariant, KpiMetricTooltip } from './kpi-card.model';

/**
 * Dumb Component atômico e reutilizável para apresentação de um card de KPI analítico.
 * Centraliza layout, estilos, ícone temático, altura uniforme e alinhamento estável entre todos os cards.
 * Explicações contextuais e recomendações são acessíveis exclusivamente pelo botão/popover MetricTooltip.
 */
@Component({
  selector: 'app-kpi-card',
  standalone: true,
  imports: [CommonModule, MetricTooltipComponent],
  templateUrl: './kpi-card.component.html',
  styleUrls: ['./kpi-card.component.scss'],
})
export class KpiCardComponent {
  /** Título/rótulo principal da métrica */
  @Input({ required: true }) title: string = '';

  /** Valor principal da métrica formatado */
  @Input() value?: string | number | null;

  /** Variante de estilo/cor do ícone */
  @Input() iconVariant: KpiIconVariant = 'neutral';

  /** Indicador de carregamento assíncrono */
  @Input() loading: boolean = false;

  /** Texto exibido enquanto o valor está sendo calculado */
  @Input() loadingText: string = 'Calculando...';

  /** Informações para o botão/popover de explicação */
  @Input() tooltip?: KpiMetricTooltip | null;
}
