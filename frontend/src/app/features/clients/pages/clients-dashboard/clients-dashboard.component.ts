import { Component, inject } from '@angular/core';
import { CommonModule, AsyncPipe, CurrencyPipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { BreakpointObserver } from '@angular/cdk/layout';
import { toSignal } from '@angular/core/rxjs-interop';
import { BehaviorSubject, catchError, combineLatest, map, Observable, of, switchMap, tap } from 'rxjs';
import { TranslocoPipe, TranslocoService } from '@jsverse/transloco';
import { ButtonComponent } from '../../../../shared/components/ui/button/button-component';
import { DesktopOnlyNoticeComponent } from '../../../../shared/components/feedback/desktop-only-notice/desktop-only-notice.component';
import { ClientApiService } from '../../data/client-api.service';
import { CustomerDashboardDto } from '../../models/customer-dashboard.model';
import { ClientKpiCardsComponent } from '../../components/client-kpi-cards/client-kpi-cards.component';
import { LoadingSpinnerComponent } from '../../../../shared/components/ui/loading-spinner/loading-spinner.component';
import { PeriodFilterComponent } from '../../../../shared/components/ui/period-filter/period-filter.component';
import { PeriodFilterValue } from '../../../../shared/components/ui/period-filter/period-filter.model';
import { ToastService } from '../../../../core/services/toast.service';
import { MetricTooltipComponent } from '../../../../shared/components/feedback/metric-tooltip/metric-tooltip.component';
import { PaginationComponent } from '../../../../shared/components/lists/generic-pagination/pagination-component';
import { ClientRfvDto } from '../../models/customer-dashboard.model';

/**
 * Smart Component para o painel de BI de Clientes, Relacionamento (CRM) e Matriz RFV.
 * Consome `/clients/dashboard` com filtros de mês e ano.
 */
@Component({
  selector: 'app-clients-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    AsyncPipe,
    CurrencyPipe,
    DecimalPipe,
    RouterLink,
    TranslocoPipe,
    ButtonComponent,
    DesktopOnlyNoticeComponent,
    ClientKpiCardsComponent,
    LoadingSpinnerComponent,
    PeriodFilterComponent,
    MetricTooltipComponent,
    PaginationComponent,
  ],
  templateUrl: './clients-dashboard.component.html',
  styleUrl: './clients-dashboard.component.scss',
})
export class ClientsDashboardComponent {
  private readonly clientApiService = inject(ClientApiService);
  private readonly breakpointObserver = inject(BreakpointObserver);
  private readonly toastService = inject(ToastService);
  private readonly translocoService = inject(TranslocoService);

  readonly isDesktop = toSignal(
    this.breakpointObserver.observe('(min-width: 768px)').pipe(map((result) => result.matches)),
    { initialValue: true },
  );

  loading = true;

  currentPage = 1;
  readonly itemsPerPage = 8;

  currentMonth = new Date().getMonth() + 1;
  currentYear = new Date().getFullYear();
  readonly years: number[] = [this.currentYear, this.currentYear - 1, this.currentYear - 2];

  selectedMonth = this.currentMonth;
  selectedYear = this.currentYear;

  selectedMonth$ = new BehaviorSubject<number>(this.currentMonth);
  selectedYear$ = new BehaviorSubject<number>(this.currentYear);

  readonly dashboard$: Observable<CustomerDashboardDto | null> = combineLatest([
    this.selectedMonth$,
    this.selectedYear$,
  ]).pipe(
    tap(() => (this.loading = true)),
    switchMap(([month, year]) => {
      const m = month > 0 ? month : undefined;
      return this.clientApiService.getCustomerDashboard(m, year).pipe(
        tap(() => (this.loading = false)),
        catchError((err) => {
          console.error('Erro ao buscar métricas de BI de clientes:', err);
          this.toastService.showError(this.translocoService.translate('clients.bi.loadError'));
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

  getPaginatedClients(clients: ClientRfvDto[]): ClientRfvDto[] {
    if (!clients || clients.length === 0) return [];
    const start = (this.currentPage - 1) * this.itemsPerPage;
    return clients.slice(start, start + this.itemsPerPage);
  }

  onPageChange(page: number): void {
    this.currentPage = page;
  }

  getClusterBadgeClass(clusterName: string): string {
    switch (clusterName) {
      case 'Campeões':
        return 'badge-champions';
      case 'Fiéis':
        return 'badge-loyal';
      case 'Promissores':
        return 'badge-potential';
      case 'Em Risco':
        return 'badge-risk';
      default:
        return 'badge-inactive';
    }
  }
}
