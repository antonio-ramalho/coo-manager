import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TranslocoPipe } from '@jsverse/transloco';
import { LucideCalendar } from '@lucide/angular';
import { PeriodFilterValue } from './period-filter.model';

export interface MonthOption {
  value: number;
  labelKey: string;
}

/**
 * Dumb Component para seleção de período temporal (Mês e Ano) em painéis analíticos e relatórios.
 * Centraliza estilização, ícones, acessibilidade e emissão padronizada de eventos.
 */
@Component({
  selector: 'app-period-filter',
  standalone: true,
  imports: [CommonModule, FormsModule, TranslocoPipe, LucideCalendar],
  templateUrl: './period-filter.component.html',
  styleUrls: ['./period-filter.component.scss'],
})
export class PeriodFilterComponent {
  @Input() selectedMonth: number = new Date().getMonth() + 1;
  @Input() selectedYear: number = new Date().getFullYear();
  @Input() disabled: boolean = false;
  @Input() years: number[] = [
    new Date().getFullYear(),
    new Date().getFullYear() - 1,
    new Date().getFullYear() - 2,
  ];

  @Output() periodChange = new EventEmitter<PeriodFilterValue>();

  readonly months: MonthOption[] = [
    { value: 0, labelKey: 'common.period.allMonths' },
    { value: 1, labelKey: 'common.period.january' },
    { value: 2, labelKey: 'common.period.february' },
    { value: 3, labelKey: 'common.period.march' },
    { value: 4, labelKey: 'common.period.april' },
    { value: 5, labelKey: 'common.period.may' },
    { value: 6, labelKey: 'common.period.june' },
    { value: 7, labelKey: 'common.period.july' },
    { value: 8, labelKey: 'common.period.august' },
    { value: 9, labelKey: 'common.period.september' },
    { value: 10, labelKey: 'common.period.october' },
    { value: 11, labelKey: 'common.period.november' },
    { value: 12, labelKey: 'common.period.december' },
  ];

  onMonthChange(newMonth: number): void {
    this.selectedMonth = Number(newMonth);
    this.emitChange();
  }

  onYearChange(newYear: number): void {
    this.selectedYear = Number(newYear);
    this.emitChange();
  }

  private emitChange(): void {
    this.periodChange.emit({
      month: this.selectedMonth,
      year: this.selectedYear,
    });
  }
}
