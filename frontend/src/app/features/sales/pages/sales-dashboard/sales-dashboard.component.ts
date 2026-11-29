import { Component, inject } from '@angular/core';
import { CommonModule, AsyncPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { BreakpointObserver } from '@angular/cdk/layout';
import { toSignal } from '@angular/core/rxjs-interop';
import { BehaviorSubject, catchError, combineLatest, map, Observable, of, switchMap, tap } from 'rxjs';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { ButtonComponent } from '../../../../shared/components/ui/button/button-component';
import { DesktopOnlyNoticeComponent } from '../../../../shared/components/feedback/desktop-only-notice/desktop-only-notice.component';
import { SalesApiService } from '../../data/sales-api.service';
import { SalesDashboardDto } from '../../models/sales-dashboard.model';
import { SalesKpiCardsComponent } from '../../components/sales-kpi-cards/sales-kpi-cards.component';
import { SalesAbcChartComponent } from '../../components/sales-abc-chart/sales-abc-chart.component';
import { SalesMonthlyChartComponent } from '../../components/sales-monthly-chart/sales-monthly-chart.component';
import { LoadingSpinnerComponent } from '../../../../shared/components/ui/loading-spinner/loading-spinner.component';
import { PeriodFilterComponent } from '../../../../shared/components/ui/period-filter/period-filter.component';
import { PeriodFilterValue } from '../../../../shared/components/ui/period-filter/period-filter.model';
import { ToastService } from '../../../../core/services/toast.service';

/**
 * Smart Component para o painel de BI de Vendas e Curva ABC.
 * Permite filtrar por Mês e Ano, consumindo o endpoint consolidado de BI do backend.
 */
@Component({
  selector: 'app-sales-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    AsyncPipe,
    RouterLink,
    TranslocoPipe,
    ButtonComponent,
    DesktopOnlyNoticeComponent,
    SalesKpiCardsComponent,
    SalesAbcChartComponent,
    SalesMonthlyChartComponent,
    LoadingSpinnerComponent,
    PeriodFilterComponent,
  ],
  templateUrl: './sales-dashboard.component.html',
  styleUrl: './sales-dashboard.component.scss',
})
export class SalesDashboardComponent {
  private readonly salesApiService = inject(SalesApiService);
  private readonly breakpointObserver = inject(BreakpointObserver);
  private readonly toastService = inject(ToastService);
  private readonly translocoService = inject(TranslocoService);

  readonly isDesktop = toSignal(
    this.breakpointObserver.observe('(min-width: 768px)').pipe(map((result) => result.matches)),
    { initialValue: true },
  );

  loading = true;

  currentMonth = new Date().getMonth() + 1;
  currentYear = new Date().getFullYear();
  readonly years: number[] = [this.currentYear, this.currentYear - 1, this.currentYear - 2];

  selectedMonth = this.currentMonth;
  selectedYear = this.currentYear;

  selectedMonth$ = new BehaviorSubject<number>(this.currentMonth);
  selectedYear$ = new BehaviorSubject<number>(this.currentYear);

  readonly dashboard$: Observable<SalesDashboardDto | null> = combineLatest([
    this.selectedMonth$,
    this.selectedYear$,
  ]).pipe(
    tap(() => (this.loading = true)),
    switchMap(([month, year]) => {
      const m = month > 0 ? month : undefined;
      return this.salesApiService.getSalesDashboard(m, year).pipe(
        tap(() => (this.loading = false)),
        catchError((err) => {
          console.error('Erro ao buscar métricas de BI de vendas:', err);
          this.toastService.showError(this.translocoService.translate('sales.bi.loadError'));
          this.loading = false;
          return of(null);
        }),
      );
    }),
  );

  onPeriodChange(filter: PeriodFilterValue): void {
    this.selectedMonth = filter.month;
    this.selectedYear = filter.year;
    this.selectedMonth$.next(filter.month);
    this.selectedYear$.next(filter.year);
  }
}
