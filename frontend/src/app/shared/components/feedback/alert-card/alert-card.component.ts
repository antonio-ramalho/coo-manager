import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  LucideAlertTriangle,
  LucideCalendarClock,
  LucideCheckCircle2,
  LucideChevronRight,
} from '@lucide/angular';
import { AlertCardItem } from './alert-card.model';

/**
 * Dumb Component genérico para renderização de cards laterais de alerta
 * (vencimento próximo / atraso ou expiração), com scroll interno, contadores,
 * status visual e rodapé totalizador.
 */
@Component({
  selector: 'app-alert-card',
  standalone: true,
  imports: [
    CommonModule,
    LucideCalendarClock,
    LucideAlertTriangle,
    LucideCheckCircle2,
    LucideChevronRight,
  ],
  templateUrl: './alert-card.component.html',
  styleUrls: ['./alert-card.component.scss'],
})
export class AlertCardComponent {
  @Input({ required: true }) title = '';
  @Input() variant: 'upcoming' | 'overdue' = 'upcoming';
  @Input() count = 0;
  @Input() items: AlertCardItem[] = [];
  @Input() loading = false;
  @Input() loadingText = 'Verificando...';
  @Input() emptyTitle = 'Tudo em dia';
  @Input() emptySubtitle?: string;
  @Input() footerLabel?: string;
  @Input() footerTotalText?: string;
  @Input() footerVariant?: 'upcoming' | 'overdue';

  @Output() itemClick = new EventEmitter<AlertCardItem>();
}
