import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { TranslocoPipe } from '@jsverse/transloco';
import { LucideAlertTriangle, LucideCalendarClock, LucideCheckCircle2, LucideChevronRight } from '@lucide/angular';
import { InstallmentAlertsDto } from '../../models/sales-transaction.model';

@Component({
  selector: 'app-sales-alerts-widget',
  standalone: true,
  imports: [
    CommonModule,
    CurrencyPipe,
    TranslocoPipe,
    LucideCalendarClock,
    LucideAlertTriangle,
    LucideCheckCircle2,
    LucideChevronRight,
  ],
  templateUrl: './sales-alerts-widget.component.html',
  styleUrls: ['./sales-alerts-widget.component.scss'],
})
export class SalesAlertsWidgetComponent {
  @Input() alerts: InstallmentAlertsDto | null = null;
  @Input() loading = false;

  @Output() viewSale = new EventEmitter<number>();
  @Output() openInstallments = new EventEmitter<number>();
}
