import { Component, Input, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ConnectedPosition, OverlayModule } from '@angular/cdk/overlay';
import { LucideInfo } from '@lucide/angular';

/**
 * Componente de Tooltip / Popover explicativo de métricas analíticas.
 * Exibe a descrição e a recomendação prática contextual, sem poluição de fórmulas matemáticas.
 * Renderiza via Angular CDK Overlay para garantir prioridade visual e zero cortes de container.
 */
@Component({
  selector: 'app-metric-tooltip',
  standalone: true,
  imports: [CommonModule, OverlayModule, LucideInfo],
  templateUrl: './metric-tooltip.component.html',
  styleUrls: ['./metric-tooltip.component.scss'],
})
export class MetricTooltipComponent {
  @Input({ required: true }) title = '';
  @Input({ required: true }) description = '';
  @Input() tip?: string;
  @Input() recommendation?: string;

  get tipOrRecommendation(): string | undefined {
    return this.recommendation || this.tip;
  }

  readonly isVisible = signal(false);

  readonly overlayPositions: ConnectedPosition[] = [
    {
      originX: 'center',
      originY: 'top',
      overlayX: 'center',
      overlayY: 'bottom',
      offsetY: -8,
    },
    {
      originX: 'center',
      originY: 'bottom',
      overlayX: 'center',
      overlayY: 'top',
      offsetY: 8,
    },
    {
      originX: 'end',
      originY: 'top',
      overlayX: 'end',
      overlayY: 'bottom',
      offsetY: -8,
    },
    {
      originX: 'end',
      originY: 'bottom',
      overlayX: 'end',
      overlayY: 'top',
      offsetY: 8,
    },
  ];

  show(): void {
    this.isVisible.set(true);
  }

  hide(): void {
    this.isVisible.set(false);
  }

  toggle(): void {
    this.isVisible.update((v) => !v);
  }
}
