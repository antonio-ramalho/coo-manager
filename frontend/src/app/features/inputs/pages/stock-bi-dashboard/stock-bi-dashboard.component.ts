import { Component, inject } from '@angular/core';
import { CommonModule, AsyncPipe, CurrencyPipe, DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { BreakpointObserver } from '@angular/cdk/layout';
import { toSignal } from '@angular/core/rxjs-interop';
import { BehaviorSubject, catchError, combineLatest, map, Observable, of, switchMap, tap } from 'rxjs';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { ButtonComponent } from '../../../../shared/components/ui/button/button-component';
import { DesktopOnlyNoticeComponent } from '../../../../shared/components/feedback/desktop-only-notice/desktop-only-notice.component';
import { InventoryApiService } from '../../data/inventory-api.service';
import { StockBiDashboardDto } from '../../models/stock-bi-dashboard.model';
import { StockBiKpiCardsComponent } from '../../components/stock-bi-kpi-cards/stock-bi-kpi-cards.component';
import { LoadingSpinnerComponent } from '../../../../shared/components/ui/loading-spinner/loading-spinner.component';
import { PeriodFilterComponent } from '../../../../shared/components/ui/period-filter/period-filter.component';
import { PeriodFilterValue } from '../../../../shared/components/ui/period-filter/period-filter.model';
import { ToastService } from '../../../../core/services/toast.service';
import { PaginationComponent } from '../../../../shared/components/lists/generic-pagination/pagination-component';
import { StockLossDetailDto } from '../../models/stock-bi-dashboard.model';

/**
 * Smart Component para o painel de BI de Estoque, Armazém e Risco Financeiro.
 * Permite filtrar por Mês e Ano, consumindo o endpoint consolidado `/input-batches/dashboard/bi`.
 */
@Component({
  selector: 'app-stock-bi-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    AsyncPipe,
    CurrencyPipe,
    DatePipe,
    RouterLink,
    TranslocoPipe,
    ButtonComponent,
    DesktopOnlyNoticeComponent,
    StockBiKpiCardsComponent,
    LoadingSpinnerComponent,
    PeriodFilterComponent,
    PaginationComponent,
  ],
  templateUrl: './stock-bi-dashboard.component.html',
  styleUrl: './stock-bi-dashboard.component.scss',
})
export class StockBiDashboardComponent {
  private readonly inventoryApiService = inject(InventoryApiService);
  private readonly breakpointObserver = inject(BreakpointObserver);
  private readonly toastService = inject(ToastService);
  private readonly translocoService = inject(TranslocoService);

  readonly isDesktop = toSignal(
    this.breakpointObserver.observe('(min-width: 768px)').pipe(map((result) => result.matches)),
    { initialValue: true },
  );

  loading = true;

  currentPage = 1;
  readonly itemsPerPage = 5;

  currentMonth = new Date().getMonth() + 1;
  currentYear = new Date().getFullYear();
  readonly years: number[] = [this.currentYear, this.currentYear - 1, this.currentYear - 2];

  selectedMonth = this.currentMonth;
  selectedYear = this.currentYear;

  selectedMonth$ = new BehaviorSubject<number>(this.currentMonth);
  selectedYear$ = new BehaviorSubject<number>(this.currentYear);

  readonly dashboard$: Observable<StockBiDashboardDto | null> = combineLatest([
    this.selectedMonth$,
    this.selectedYear$,
  ]).pipe(
    tap(() => (this.loading = true)),
    switchMap(([month, year]) => {
      const m = month > 0 ? month : undefined;
      return this.inventoryApiService.getStockBiDashboard(m, year).pipe(
        tap(() => (this.loading = false)),
        catchError((err) => {
          console.error('Erro ao buscar métricas de BI de estoque:', err);
          this.toastService.showError(this.translocoService.translate('inputs.bi.loadError'));
          this.loading = false;
          return of(null);
        }),
      );
    }),
  );

  onPeriodChange(filter: PeriodFilterValue): void {
    this.currentPage = 1;
    this.selectedMonth = filter.month;
    this.selectedYear = filter.year;
    this.selectedMonth$.next(filter.month);
    this.selectedYear$.next(filter.year);
  }

  getPaginatedLossBatches(batches: StockLossDetailDto[]): StockLossDetailDto[] {
    if (!batches || batches.length === 0) return [];
    const start = (this.currentPage - 1) * this.itemsPerPage;
    return batches.slice(start, start + this.itemsPerPage);
  }

  onPageChange(page: number): void {
    this.currentPage = page;
  }
}
