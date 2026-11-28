import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { Page } from '../../../core/models/page.model';
import { SalesDashboardDto } from '../models/sales-dashboard.model';
import {
  InstallmentAlertsDto,
  RecentSaleItem,
  RefundSaleDto,
  SalesDto,
  SalesInsertDto,
  SalesTableItem,
} from '../models/sales-transaction.model';

@Injectable({ providedIn: 'root' })
export class SalesApiService {
  private finalHttp = inject(HttpClient);
  private readonly purchaseUrl = `${environment.apiUrl}/purchase`;
  private readonly dashboardUrl = `${environment.apiUrl}/input-batches/dashboard/sales`;

  findPaged(
    page: number = 0,
    size: number = 10,
    searchTerm: string = '',
  ): Observable<Page<SalesTableItem>> {
    const params = new HttpParams({
      fromObject: {
        page,
        size,
        ...(searchTerm ? { searchTerm } : {}),
      },
    });

    return this.finalHttp.get<Page<SalesTableItem>>(`${this.purchaseUrl}/paged`, { params });
  }

  findRecent(): Observable<RecentSaleItem[]> {
    return this.finalHttp.get<RecentSaleItem[]>(`${this.purchaseUrl}/recent`);
  }

  processSale(dto: SalesInsertDto): Observable<SalesDto> {
    return this.finalHttp.post<SalesDto>(this.purchaseUrl, dto);
  }

  getSalesDashboard(month?: number, year?: number): Observable<SalesDashboardDto> {
    let params = new HttpParams();
    if (month) params = params.set('month', month);
    if (year) params = params.set('year', year);
    return this.finalHttp.get<SalesDashboardDto>(this.dashboardUrl, { params });
  }

  getSaleById(id: number): Observable<SalesDto> {
    return this.finalHttp.get<SalesDto>(`${this.purchaseUrl}/${id}`);
  }

  cancelSale(id: number): Observable<void> {
    return this.finalHttp.delete<void>(`${this.purchaseUrl}/${id}`);
  }

  registerPayment(id: number): Observable<SalesDto> {
    return this.finalHttp.patch<SalesDto>(`${this.purchaseUrl}/${id}`, {});
  }

  payInstallment(purchaseId: number, installmentId: number, paymentDate?: string): Observable<SalesDto> {
    const body = paymentDate ? { paymentDate } : {};
    return this.finalHttp.patch<SalesDto>(`${this.purchaseUrl}/${purchaseId}/installments/${installmentId}/pay`, body);
  }

  refundSale(purchaseId: number, reason: string): Observable<SalesDto> {
    const body: RefundSaleDto = { reason };
    return this.finalHttp.post<SalesDto>(`${this.purchaseUrl}/${purchaseId}/refund`, body);
  }

  getInstallmentAlerts(days: number = 5): Observable<InstallmentAlertsDto> {
    const params = new HttpParams().set('days', days);
    return this.finalHttp.get<InstallmentAlertsDto>(`${this.purchaseUrl}/installments/alerts`, { params });
  }

  downloadReceiptPdf(purchaseId: number): Observable<Blob> {
    return this.finalHttp.get(`${this.purchaseUrl}/${purchaseId}/print`, {
      responseType: 'blob',
    });
  }
}
