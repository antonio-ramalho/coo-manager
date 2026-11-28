import { Component, DestroyRef, inject, signal } from '@angular/core';
import { CommonModule, AsyncPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { BreakpointObserver } from '@angular/cdk/layout';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { TranslocoPipe } from '@jsverse/transloco';
import { BehaviorSubject, combineLatest, map, Observable, switchMap, catchError, of, tap } from 'rxjs';
import { ButtonComponent } from '../../../../shared/components/ui/button/button-component';
import { DesktopOnlyNoticeComponent } from '../../../../shared/components/feedback/desktop-only-notice/desktop-only-notice.component';
import { SalesTableComponent } from '../../components/sales-table/sales-table.component';
import { SalesAlertsWidgetComponent } from '../../components/sales-alerts-widget/sales-alerts-widget.component';
import { SaleDetailsDialogComponent } from '../../components/sale-details-dialog/sale-details-dialog.component';
import { SaleInstallmentsDialogComponent } from '../../components/sale-installments-dialog/sale-installments-dialog.component';
import { SaleRefundDialogComponent } from '../../components/sale-refund-dialog/sale-refund-dialog.component';
import { ConfirmationDialogComponent } from '../../../../shared/components/feedback/confirmation-dialog/confirmation-dialog.component';
import { SalesApiService } from '../../data/sales-api.service';
import { ToastService } from '../../../../core/services/toast.service';
import { InstallmentAlertsDto, SalesDto, SalesTableItem } from '../../models/sales-transaction.model';
import { Page } from '../../../../core/models/page.model';

@Component({
  selector: 'app-sales-page',
  standalone: true,
  imports: [
    CommonModule,
    AsyncPipe,
    RouterLink,
    TranslocoPipe,
    ButtonComponent,
    DesktopOnlyNoticeComponent,
    SalesTableComponent,
    SalesAlertsWidgetComponent,
    SaleDetailsDialogComponent,
    SaleInstallmentsDialogComponent,
    SaleRefundDialogComponent,
    ConfirmationDialogComponent,
  ],
  templateUrl: './sales-page.component.html',
  styleUrls: ['./sales-page.component.scss'],
})
export class SalesPageComponent {
  private readonly breakpointObserver = inject(BreakpointObserver);
  private readonly salesService = inject(SalesApiService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  readonly isDesktop = toSignal(
    this.breakpointObserver.observe('(min-width: 768px)').pipe(map((result) => result.matches)),
    { initialValue: true },
  );

  readonly pageIndex$ = new BehaviorSubject<number>(0);
  readonly searchTerm$ = new BehaviorSubject<string>('');
  private readonly refreshTrigger$ = new BehaviorSubject<void>(undefined);

  loadingSales = false;
  loadingAlerts = false;

  readonly isDetailsOpen = signal(false);
  readonly loadingDetails = signal(false);
  readonly selectedSaleDetails = signal<SalesDto | null>(null);

  readonly isInstallmentsOpen = signal(false);
  readonly loadingInstallments = signal(false);
  readonly selectedInstallmentsSale = signal<SalesDto | null>(null);
  readonly payingInstallmentId = signal<number | null>(null);

  readonly isRefundOpen = signal(false);
  readonly refundingSaleId = signal<number | null>(null);
  readonly loadingRefund = signal(false);

  readonly isCancelConfirmOpen = signal(false);
  readonly cancelingSaleId = signal<number | null>(null);
  readonly isCanceling = signal(false);

  readonly pagedSales$: Observable<Page<SalesTableItem>> = combineLatest([
    this.pageIndex$,
    this.searchTerm$,
    this.refreshTrigger$,
  ]).pipe(
    tap(() => (this.loadingSales = true)),
    switchMap(([page, term]) =>
      this.salesService.findPaged(page, 10, term).pipe(
        catchError((err) => {
          console.error('Erro ao buscar vendas paginadas:', err);
          return of({
            content: [],
            totalElements: 0,
            totalPages: 1,
            first: true,
            last: true,
            pageable: { pageNumber: 0, pageSize: 10 },
          });
        }),
      ),
    ),
    tap(() => (this.loadingSales = false)),
  );

  readonly installmentAlerts$: Observable<InstallmentAlertsDto | null> = this.refreshTrigger$.pipe(
    tap(() => (this.loadingAlerts = true)),
    switchMap(() =>
      this.salesService.getInstallmentAlerts(5).pipe(
        catchError((err) => {
          console.error('Erro ao buscar alertas de parcelas:', err);
          return of(null);
        }),
      ),
    ),
    tap(() => (this.loadingAlerts = false)),
  );

  onSearchChange(term: string): void {
    this.pageIndex$.next(0);
    this.searchTerm$.next(term);
  }

  onPageChange(page1Indexed: number): void {
    this.pageIndex$.next(page1Indexed - 1);
  }

  onViewDetails(id: number): void {
    this.selectedSaleDetails.set(null);
    this.loadingDetails.set(true);
    this.isDetailsOpen.set(true);

    this.salesService
      .getSaleById(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (sale) => {
          this.selectedSaleDetails.set(sale);
          this.loadingDetails.set(false);
        },
        error: (err) => {
          console.error('Erro ao buscar detalhes da venda:', err);
          this.loadingDetails.set(false);
          this.isDetailsOpen.set(false);
        },
      });
  }

  closeDetailsDialog(): void {
    this.isDetailsOpen.set(false);
    this.selectedSaleDetails.set(null);
  }

  onOpenInstallments(id: number): void {
    this.selectedInstallmentsSale.set(null);
    this.loadingInstallments.set(true);
    this.isInstallmentsOpen.set(true);

    this.salesService
      .getSaleById(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (sale) => {
          this.selectedInstallmentsSale.set(sale);
          this.loadingInstallments.set(false);
        },
        error: (err) => {
          console.error('Erro ao buscar parcelas da venda:', err);
          this.toastService.showError('Não foi possível carregar as parcelas da venda.');
          this.loadingInstallments.set(false);
          this.isInstallmentsOpen.set(false);
        },
      });
  }

  closeInstallmentsDialog(): void {
    this.isInstallmentsOpen.set(false);
    this.selectedInstallmentsSale.set(null);
  }

  onRegisterPayment(id: number): void {
    this.salesService
      .registerPayment(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (updated) => {
          this.toastService.showSuccess('Pagamento registrado com sucesso.');
          if (this.selectedSaleDetails()?.id === id) {
            this.selectedSaleDetails.set(updated);
          }
          this.refreshTrigger$.next();
        },
        error: (err: unknown) => {
          console.error(err);
        },
      });
  }

  onCancelSale(id: number): void {
    this.cancelingSaleId.set(id);
    this.isCancelConfirmOpen.set(true);
  }

  closeCancelConfirmDialog(): void {
    this.isCancelConfirmOpen.set(false);
    this.cancelingSaleId.set(null);
  }

  onConfirmCancelSale(): void {
    const id = this.cancelingSaleId();
    if (!id) return;
    this.isCanceling.set(true);
    this.salesService
      .cancelSale(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.isCanceling.set(false);
          this.toastService.showSuccess('Venda cancelada com sucesso.');
          this.closeCancelConfirmDialog();
          this.refreshTrigger$.next();
        },
        error: (err: unknown) => {
          this.isCanceling.set(false);
          console.error(err);
        },
      });
  }

  onPrintReceipt(id: number): void {
    this.salesService
      .downloadReceiptPdf(id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (blob) => {
          const url = window.URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = url;
          a.download = `recibo-venda-${id}.pdf`;
          a.click();
          window.URL.revokeObjectURL(url);
          this.toastService.showSuccess('Recibo gerado com sucesso!');
        },
        error: (err) => {
          console.error('Erro ao gerar recibo PDF:', err);
          this.toastService.showError('Não foi possível gerar o recibo da venda.');
        },
      });
  }

  onPayInstallment(event: { purchaseId: number; installmentId: number }): void {
    this.payingInstallmentId.set(event.installmentId);
    this.salesService
      .payInstallment(event.purchaseId, event.installmentId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (updated) => {
          this.toastService.showSuccess('Parcela quitada com sucesso!');
          this.selectedInstallmentsSale.set(updated);
          if (this.selectedSaleDetails()?.id === event.purchaseId) {
            this.selectedSaleDetails.set(updated);
          }
          this.payingInstallmentId.set(null);
          this.refreshTrigger$.next();
        },
        error: (err: any) => {
          this.payingInstallmentId.set(null);
          const msg = err?.error?.message || 'Não foi possível quitar a parcela.';
          this.toastService.showError(msg);
        },
      });
  }

  onRefundSale(id: number): void {
    this.refundingSaleId.set(id);
    this.isRefundOpen.set(true);
  }

  closeRefundDialog(): void {
    this.isRefundOpen.set(false);
    this.refundingSaleId.set(null);
  }

  onConfirmRefund(event: { id: number; reason: string }): void {
    this.loadingRefund.set(true);
    this.salesService
      .refundSale(event.id, event.reason)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (updated) => {
          this.loadingRefund.set(false);
          this.toastService.showSuccess('Venda estornada com sucesso! O estoque foi reposto.');
          this.closeRefundDialog();
          if (this.selectedSaleDetails()?.id === event.id) {
            this.selectedSaleDetails.set(updated);
          }
          this.refreshTrigger$.next();
        },
        error: (err: any) => {
          this.loadingRefund.set(false);
          const msg = err?.error?.message || 'Não foi possível estornar a venda.';
          this.toastService.showError(msg);
        },
      });
  }
}
